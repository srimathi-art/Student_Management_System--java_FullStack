# Sample QR Codes

The QR scanner expects a QR code whose payload is simply the student's
`studentId` string, e.g.:

```
IT2025001
```

You can generate test QR codes for the seeded sample students
(IT2025001 ... IT2025005) using any free online QR generator
(e.g. https://www.qr-code-generator.com/) by entering the student ID as
plain text, or generate them locally with Python:

```bash
pip install qrcode[pil]
python3 - << 'PY'
import qrcode
for i in range(1, 6):
    sid = f"IT202500{i}"
    img = qrcode.make(sid)
    img.save(f"{sid}.png")
PY
```

Print or display the resulting PNG files and scan them from
`/admin/attendance` or `/student/scanner` in the running application.
