# MST2 胎溫顯示（Delphi MIB2 Standard）

在 VW Delphi MST2 主機的原廠胎壓畫面上顯示四輪胎溫。

這是 [tetesh/mst2-delphi-mod](https://github.com/tetesh/mst2-delphi-mod) 的**附加功能**，不是該專案的官方版本。地圖、CarPlay 等功能請看原專案。

## 來源與致謝
- [tetesh/mst2-delphi-mod](https://github.com/tetesh/mst2-delphi-mod)：安裝器與地圖 mod（授權見該專案的 LICENSE.md）
- [omono](https://github.com/omono)：提供原始胎溫檔案，本專案在其基礎上修改

## 目前放了什麼
| 檔案 | 用途 |
|---|---|
| `tools/Patcher.java` | 用 ASM 在原廠類別裡插入呼叫點 |
| `src/vw/ui/tyretemperature/Hook.java` | 插入點呼叫的橋接程式 |

**沒有放**：原廠韌體檔案、修改後的原廠類別、胎溫 jar、安裝包。所以只靠這個 repo **還不能直接安裝或編譯**。
這裡的原始碼是較早的版本，和目前車上使用的安裝包不完全相同。

## 測試環境
- 軟體 MST2_CN_VW_P0890D，HMI H29.319.58，變體 17265（亞洲版）
- 需要直接式胎壓偵測（胎內有感測器）
- 剛上車沒有溫度數值是正常的，測試車約行駛 30 公里後才收到資料

其他軟體版本沒有測過。

## 運作方式
- 在原廠 `HsmTargetCarService` 的胎壓資料回呼插入一行，取得胎溫
- 在原廠 `View` 的畫面生命週期插入呼叫，只在胎壓畫面畫上溫度
- 類別要用 `-Xbootclasspath/p:` 排在原廠前面才會生效

## 打包注意
`release.json` 和 `mst2-menu-info.conf` 的版本號**要一起改**。只改一個，安裝會顯示成功，但 CarPlay 選單會消失。

## 風險
改車機韌體可能讓主機無法開機。請先完整備份，風險自負。本專案與 Volkswagen、Delphi 無關。
