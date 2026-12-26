# BambooMod 26.4.1 (NeoForge)

[rubnsn/bambooo](https://github.com/rubnsn/bambooo)（Minecraft 1.20.1 / Forge）を **Minecraft 26.4.1 / NeoForge** に移植した非公式フォークです。
1.20.1版は本家をご利用ください。このフォークの不具合は本家に報告しないでください。

[簡易説明書！(v0.6)](https://github.com/rubnsn/bambooo/wiki)（本家 1.20.1版）

古のいぶつ
ライセンス守って非商用に限り再配布ヨシ

## 動作環境

| | |
|---|---|
| Minecraft | 26.4.1 |
| NeoForge | 26.4.1.5-beta で動作確認 |
| Java | 25 |
| 任意 | JEI（MezzConfigも必要）、Jade |

## 本家からの主な変更点

1.20.1-0.6.2 を元にしています。

### 移植
- Forge 1.20.1 から NeoForge 26.4.1 に移植
- JEIとJadeの対応を26.4.1版に更新
- 自動テストを追加（`src/gametest`）

### 追加
- モミジ、イチョウ、ヒノキの葉の色を設定で切り替え可能に（初期値は原作の色）
- 影MOD使用時の温泉水の見え方を設定で選択可能に
- 人型の生き物に変身したとき、一人称の腕もその姿に
- 雨戸、鎧板、鎧板ハーフブロック、縁無しゴザ
- 願い事を絵で選べるメニュー（文字の入力もそのまま使える）
- 願い事の繁体字・簡体字中国語対応、「物品 名前」でのアイテム指定

### 修正・仕様変更
- ラマの仲間の蔵を15マス固定に（元はマスがなく使えなかった）
- クモに変身中、壁を登れるように
- 二段重ねのハーフブロックを壊すと2個落ちるように
- フィギュアのポーズは、元の動きに角度を足す方式に
- 布団はネザーで使っても爆発しない
- 願い事の制限時間を20秒から5分に
- 旅行の願いで地中や水中に出ないように。見つからないときは選び直せる
- 1〜2文字の願いが、似た別の願い（死など）に化けないように
- 設定画面をNeoForge標準のものに変更

### 未対応・注意
- HeatAndClimateとの連携はなし
- 1.20.1のワールドにあるカットブロックとミニチュアの中身は引き継がれない
- 木、タケノコ、鉱石、村などは新しく生成されたチャンクにのみ出現

## ビルド

JDK 25 が必要です。

```
gradlew build
gradlew runGameTestServer
```

## License 

オリジナルの作者は [rubnsn (Ruby)](https://github.com/rubnsn/bambooo) です。このフォークはコードと資産に変更を加えており、本家と同じライセンスで配布します。

Dual license:

- **Code** (`src/main/java/**`, `src/main/resources/data/**`, `build.gradle` etc.): **MMPL-1.0.1** (Minecraft Mod Public License v1.0.1) — see [LICENSE](LICENSE) and https://spdx.org/licenses/MMPL-1.0.1.html
- **Assets** (`src/main/resources/assets/bamboomod/**` — models, blockstates, textures, lang, particles): **CC BY-NC-SA 4.0** (Creative Commons Attribution-NonCommercial-ShareAlike 4.0) — https://creativecommons.org/licenses/by-nc-sa/4.0/deed.ja

SPDX: `MMPL-1.0.1 AND CC-BY-NC-SA-4.0` / `gradle.properties:mod_license=MMPL-1.0.1` → `mods.toml:license` に展開。

- MODパック同梱（無償配布）は許可。資産の商用利用（販売・有料配布・商用AI学習等）は要許諾。資産の改変配布は CC BY-NC-SA 4.0 継承が条件（ShareAlike）。
- バイナリ再配布時はソース入手手段を無償提供すること（MMPL §6）。
- `Derived code` (§5) は別ライセンス可。Minecraft本体の所有が前提 (§1)。無保証 (§2)。

Full texts: see [LICENSE](LICENSE).
