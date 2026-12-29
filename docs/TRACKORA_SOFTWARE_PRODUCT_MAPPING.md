# TRACKORA — SOFTWARE PRODUCT MAPPING

**Status:** `PARTIAL` (Byte-level evidence proves 4 MSI filenames are 1 single binary; vendor/commercial mapping requires owner confirmation)

---

## 1. Cross-Asset Evidence Comparison

| Question | Observed Evidence | Classification |
|---|---|---|
| Do the 4 MSI files represent 4 separate products, 4 variants, or 4 distribution copies? | **All 4 MSI files have identical size (`106,937,316` bytes) and identical SHA-256 (`E25856F8A276C7893CD75B8E839F4CF6A80A6EB7E13981A34162BA6068183EA8`).** They are **4 distribution copies of one single Windows MSI package** (not 4 distinct binaries). | `PASS` (Evidence-proven) |
| What does `TRACKORA Installation Process.docx` describe? | A single `trackora` application (`Win+R` -> `trackora`, enter license key, click `Activate`), signed `Team Enterprise RED ALERT Software`. | `PARTIAL` |
| How do the 1,150 keys map to products/plans? | `Trackora 1150 License Keys.xlsx` is a single column (`A1:A1154`) of `1,150` unique 8-char alphanumeric keys with **no product or plan column**. | `BLOCKED` |

## 2. Unresolved Vendor / Owner Questions (`UNKNOWN`)

1. Are the 1,150 keys valid for 1-year (`₹2,000 + GST`), 5+1 year (`₹10,000 + GST`), or both?
2. Is key activation online-validated against a vendor server, offline-validated inside the MSI app, or seat-bound?
3. Will the vendor provide an Authenticode-signed MSI (`TRACKORA_Main_Installable.msi`)?
4. Do we store a single canonical MSI binary (`TRACKORA_Main_Installable.msi`) in the Software Store catalogue instead of 4 duplicate copies?
