import org.objectweb.asm.*;
public class Patcher implements Opcodes {
    static final String HOOK = "vw/ui/tyretemperature/Hook";
    public static void main(String[] a) throws Exception {
        byte[] in = java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(a[0]));
        final String kind = a[2];
        ClassReader cr = new ClassReader(in);
        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        cr.accept(new ClassVisitor(ASM9, cw) {
            public MethodVisitor visitMethod(int acc, String name, String desc, String sig, String[] ex) {
                MethodVisitor mv = super.visitMethod(acc, name, desc, sig, ex);
                if (kind.equals("remap")) return new MethodVisitor(ASM9, mv) {
                    public void visitLdcInsn(Object cst) {
                        if (cst instanceof String) {
                            String z = (String) cst;
                            if (z.equals("/mnt/persist/JFVAG_TyreTemperature_R18.display")) cst = "/persistence/mst2-delphi-mod/tyre.display";
                            else if (z.equals("/mnt/persist/JFVAG_TyreTemperature_R18.color")) cst = "/persistence/mst2-delphi-mod/tyre.color";
                            else if (z.equals("/mnt/persist/JFVAG_TyreTemperature_R10.cache")) cst = "/persistence/mst2-delphi-mod/tyre.cache";
                        }
                        super.visitLdcInsn(cst);
                    }
                };
                if (kind.equals("hsm")) {
                    if (name.equals("dsiCarComfortUpdateRDKTireDisplay") && desc.equals("(Lorg/dsi/ifc/carcomfort/RDKTireDisplayData;I)V"))
                        return entryPair(mv, "data", "(Lorg/dsi/ifc/carcomfort/RDKTireDisplayData;I)V");
                    if (name.equals("dsiCarComfortUpdateRDKViewOptions") && desc.equals("(Lorg/dsi/ifc/carcomfort/RDKViewOptions;I)V"))
                        return entryPair(mv, "options", "(Lorg/dsi/ifc/carcomfort/RDKViewOptions;I)V");
                } else {
                    if (name.equals("init") && desc.equals("(Lde/vw/mib/widgets/models/ViewModel;)V")) return exitThis(mv, "init");
                    if (name.equals("activate") && desc.equals("()V")) return new ViewMV(mv, "activating", "activated");
                    if (name.equals("deActivate") && desc.equals("()V")) return entryThis(mv, "deactivated");
                    if (name.equals("deInit") && desc.equals("()V")) return entryThis(mv, "deactivated");
                }
                return mv;
            }
        }, 0);
        java.nio.file.Files.write(java.nio.file.Paths.get(a[1]), cw.toByteArray());
        System.out.println("patched " + kind + " -> " + a[1]);
    }
    static void callThis(MethodVisitor mv, String hook) {
        mv.visitVarInsn(ALOAD, 0);
        mv.visitMethodInsn(INVOKESTATIC, HOOK, hook, "(Lde/vw/mib/widgets/View;)V", false);
    }
    static MethodVisitor entryPair(MethodVisitor mv, final String hook, final String desc) {
        return new MethodVisitor(ASM9, mv) {
            public void visitCode() {
                super.visitCode();
                visitVarInsn(ALOAD, 1); visitVarInsn(ILOAD, 2);
                visitMethodInsn(INVOKESTATIC, HOOK, hook, desc, false);
            }
        };
    }
    static MethodVisitor entryThis(MethodVisitor mv, final String hook) {
        return new MethodVisitor(ASM9, mv) {
            public void visitCode() { super.visitCode(); callThis(this, hook); }
        };
    }
    static MethodVisitor exitThis(MethodVisitor mv, final String hook) {
        return new MethodVisitor(ASM9, mv) {
            public void visitInsn(int op) { if (op >= IRETURN && op <= RETURN) callThis(this, hook); super.visitInsn(op); }
        };
    }
    static class ViewMV extends MethodVisitor {
        final String enter, exit;
        ViewMV(MethodVisitor mv, String en, String ex) { super(ASM9, mv); enter = en; exit = ex; }
        public void visitCode() { super.visitCode(); callThis(this, enter); }
        public void visitInsn(int op) { if (op >= IRETURN && op <= RETURN) callThis(this, exit); super.visitInsn(op); }
    }
}
