# Black-box reference comparison

The reference evidence is the screenshot transcription in [V2 §3](../PRD_SPEC_Diary_v2.md#3-reference-evidence). Original images and equivalent-input reference runs were unavailable. The replica column cites source review and, where noted, the [user's physical-phone acceptance report](TEST_REPORT.md). Those replica passes do not verify reference parity. No reference APK internals were accessed.

**Matching** identifies only a concrete textual or control correspondence in the available transcription. **Different** requires evidence on both sides. **Incomplete** indicates partial evidence for a comparison; **Unknown** indicates that the reference behavior or material was not available. All visual or behavioral comparisons without equivalent observations are **unverified**.

| Flow or detail | Available reference observation | Replica evidence | Comparison |
|---|---|---|---|
| Main header wording | `دفتر خاطرات`, `خاطره‌های روزانه` | Same text in `strings.xml`; user reported AC-01 pass. | Matching — text only; visual parity unverified |
| Persian direction | Persian and RTL described | Root supplies RTL; user reported AC-01 pass. | Incomplete — equivalent layouts and typography unverified |
| Search label and field | `جستجو در عنوان یا متن` | Exact label on an outlined search field. | Matching — source/text only |
| Theme/size labels | `روشن`, `تیره`, `اندازه: کوچک`, `اندازه: بزرگ` | Same string values; stable rows/columns render the controls. | Matching — labels only; spacing and visual appearance unverified |
| Mood selector/count/Add | `حال و هوا`, `همه حال‌ها`, Persian counts, plus button | Matching literals and an Add FAB in list source; count derived from current results. | Matching — control presence only; behavior unverified |
| Memory card contents | Title, timestamp, body, mood emoji, star, marked label | All fields wired in `MemoryCard`, with marked label conditional. | Incomplete — conditional visibility, ordering and exact date format unverified |
| Editor labels | `ویرایش خاطره`, `جزئیات خاطره`, `عنوان`, `متن خاطره`, `بازگشت`, two Save actions | Shared editor with same listed labels and an Add heading. | Matching — observed editor labels only; unknown reference Add heading |
| Mood choices and marked option | Three named moods and a marked control with explanatory copy | Same mood names, proposed emoji, and a marked toggle with explanatory copy. | Matching — moods and presence only; exact emoji/help wording unverified |
| Light/Dark appearance and size presentation | Both themes and size controls described | User reported AC-25 and AC-26 passes. | Incomplete — no images to compare dimensions, colors or hierarchy |
| Add/Edit navigation and sort | A populated editor and one example of card order; path not established | User reported AC-08 and AC-11–12 passes; source sorts newest-first, stable on ties. | Unknown — reference behavior unverified |
| Validation and Save | Two visible Save actions; no failure behavior given | User reported AC-05–08 passes; separate Save parity (AC-14) unverified. | Unknown — reference behavior unverified |
| Search/filter matching | Controls visible; search rules not shown | User reported AC-19–24 passes. Rare U+10EFC remains a separate host-tested limitation. | Unknown — reference behavior unverified |
| Back and unsaved changes | Back action visible | User reported AC-13 pass; individual Back paths unspecified. | Unknown — reference behavior unverified |
| Offline, restart and backup | No reference observation supplied | User reported AC-15 pass. Offline and backup transport unverified; backup rules inspected. | Unknown — reference behavior unverified |
| Cold launch | No comparable reference timing or log supplied | Corrected replica cold launch succeeded on a physical phone in an earlier run. | Unknown — no comparative baseline |

No **Different** finding is confirmed against the reference. Direct comparison still needs privacy-safe reference screenshots or normal UI observations of equivalent inputs. The replica's own before/after crash evidence is in [FIX_REPORT.md](FIX_REPORT.md).
