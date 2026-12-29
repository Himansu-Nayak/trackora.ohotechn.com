# TRACKORA — LICENSE WORKBOOK ANALYSIS

**Source File:** `Trackora 1150 License Keys.xlsx` (`25,618` bytes)  
**Security Policy:** Read-only inspection; **no full keys printed or imported**.  
**Status:** `PARTIAL` (1,150 clean unique keys verified; missing product/plan mapping columns)

---

## 1. Workbook Structure

| Property | Observed Value |
|---|---|
| Sheet Names | `Sheet1` (1 sheet total) |
| Hidden Sheets | None (`state=visible`) |
| Dimension | `A1:A1154` (single column `A` only) |
| Total XML Rows | `1,154` |
| Non-Empty Rows | `1,151` (`Row 1` title + `1,150` key rows) |
| Empty Rows | `3` |
| Formula Cells | `0` |
| Row 1 Header / Title | `TRACKORA 1,150 Licenses` |

## 2. Key Quality & Format Characteristics

- **Populated Keys:** `1,150`
- **Unique Keys (case-insensitive):** `1,150` (`0` duplicates)
- **Invalid / Formula-Prefix Rows (`=`, `+`, `-`, `@`):** `0`
- **Whitespace / Non-Alphanumeric Rows:** `0`
- **Length Distribution:** `8` characters (`1,150 / 1,150`)
- **Pattern:** `XXXXXXXX` (uppercase alphanumeric, `1,150 / 1,150`)
- **Masked Examples:** `****-****-U7A9`, `****-****-V7E3`, `****-****-Z2J8`, ..., `****-****-J9A1`
- **Usable Key Count (format-valid & unique):** `1,150`

## 3. Mapping Gaps

- **Product Mapping Column:** Absent (`BLOCKED` — requires explicit admin product selection before import).
- **Subscription / Duration Column:** Absent (`BLOCKED` — requires explicit admin plan selection before import).
- **Import State:** Not imported (`STORE_LICENSE_ENC_KEY` / `STORE_LICENSE_HMAC_KEY` unset and DB `BLOCKED`).
