import sys
from pathlib import Path
from xml.sax.saxutils import escape

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.units import mm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (BaseDocTemplate, Frame, Image, KeepTogether, PageBreak, PageTemplate,
                                Paragraph, Spacer, Table, TableStyle, XPreformatted)
from reportlab.platypus.tableofcontents import TableOfContents

PROJECT = Path(sys.argv[1])
SHOTS = Path(sys.argv[2])
OUT = Path(sys.argv[3])
PKG = PROJECT / "app/src/main/java/id/my/jvm/customerregistration"

FONT_DIR = "/System/Library/Fonts/Supplemental/"
pdfmetrics.registerFont(TTFont("Arial", FONT_DIR + "Arial.ttf"))
pdfmetrics.registerFont(TTFont("Arial-Bold", FONT_DIR + "Arial Bold.ttf"))
pdfmetrics.registerFont(TTFont("Arial-Italic", FONT_DIR + "Arial Italic.ttf"))
pdfmetrics.registerFont(TTFont("Mono", FONT_DIR + "Courier New.ttf"))
pdfmetrics.registerFont(TTFont("Mono-Bold", FONT_DIR + "Courier New Bold.ttf"))
from reportlab.pdfbase.pdfmetrics import registerFontFamily
registerFontFamily("Arial", normal="Arial", bold="Arial-Bold", italic="Arial-Italic", boldItalic="Arial-Bold")
registerFontFamily("Mono", normal="Mono", bold="Mono-Bold", italic="Mono", boldItalic="Mono-Bold")

PRIMARY = colors.HexColor("#1F5FBF")
DARK = colors.HexColor("#191C20")
MUTED = colors.HexColor("#5A6270")
CODE_BG = colors.HexColor("#F3F5F9")
CODE_BORDER = colors.HexColor("#D5DBE5")
TIP_BG = colors.HexColor("#E8F0FE")
WARN_BG = colors.HexColor("#FFF4E0")

PAGE_W, PAGE_H = A4
MARGIN = 18 * mm
CONTENT_W = PAGE_W - 2 * MARGIN

body = ParagraphStyle("body", fontName="Arial", fontSize=10, leading=15, textColor=DARK, spaceAfter=6)
bullet = ParagraphStyle("bullet", parent=body, leftIndent=14, bulletIndent=4, spaceAfter=3)
h1 = ParagraphStyle("h1", fontName="Arial-Bold", fontSize=18, leading=23, textColor=PRIMARY, spaceBefore=4, spaceAfter=10)
h2 = ParagraphStyle("h2", fontName="Arial-Bold", fontSize=13, leading=17, textColor=DARK, spaceBefore=10, spaceAfter=6)
caption = ParagraphStyle("caption", parent=body, fontSize=8.5, leading=11, textColor=MUTED, alignment=TA_CENTER)
filelabel = ParagraphStyle("filelabel", fontName="Mono-Bold", fontSize=8, leading=10, textColor=colors.white,
                           backColor=colors.HexColor("#3B4252"), borderPadding=(4, 6, 4, 6), spaceBefore=6, spaceAfter=0)
code = ParagraphStyle("code", fontName="Mono", fontSize=6.9, leading=8.6, textColor=DARK, backColor=CODE_BG,
                      borderColor=CODE_BORDER, borderWidth=0.5, borderPadding=(5, 6, 5, 6), spaceBefore=4, spaceAfter=10)
toc_l0 = ParagraphStyle("toc0", fontName="Arial", fontSize=10.5, leading=17, leftIndent=0, textColor=DARK)

MAX_COLS = 122


def wrap_line(line):
    if len(line) <= MAX_COLS:
        return [line]
    indent = len(line) - len(line.lstrip())
    out, rest = [], line
    while len(rest) > MAX_COLS:
        cut = max(rest.rfind(" ", 0, MAX_COLS), rest.rfind(",", 0, MAX_COLS) + 1)
        if cut <= indent + 10:
            cut = MAX_COLS
        out.append(rest[:cut].rstrip())
        rest = " " * (indent + 8) + rest[cut:].lstrip()
    out.append(rest)
    return out


def code_block(text, label=None):
    lines = []
    for ln in text.rstrip("\n").split("\n"):
        lines.extend(wrap_line(ln))
    flow = [XPreformatted(escape("\n".join(lines)), code)]
    if label:
        return [Paragraph(escape(label), filelabel)] + flow
    return flow


def src(rel):
    p = PROJECT / rel
    return code_block(p.read_text(), rel)


def P(text, style=body):
    return Paragraph(text, style)


def bullets(items):
    return [Paragraph(t, bullet, bulletText="•") for t in items]


def note(text, kind="tip"):
    bg = TIP_BG if kind == "tip" else WARN_BG
    title = "Tips" if kind == "tip" else "Perhatian"
    t = Table([[Paragraph(f"<b>{title}:</b> {text}", body)]], colWidths=[CONTENT_W])
    t.setStyle(TableStyle([("BACKGROUND", (0, 0), (-1, -1), bg),
                           ("LEFTPADDING", (0, 0), (-1, -1), 10), ("RIGHTPADDING", (0, 0), (-1, -1), 10),
                           ("TOPPADDING", (0, 0), (-1, -1), 7), ("BOTTOMPADDING", (0, 0), (-1, -1), 3),
                           ("LINEBEFORE", (0, 0), (0, -1), 3, PRIMARY if kind == "tip" else colors.HexColor("#F2A100"))]))
    return [t, Spacer(1, 8)]


def shot(name, cap, width=58 * mm):
    img = Image(str(SHOTS / name))
    ratio = img.imageHeight / img.imageWidth
    img.drawWidth, img.drawHeight = width, width * ratio
    t = Table([[img], [Paragraph(cap, caption)]], colWidths=[width + 6])
    t.setStyle(TableStyle([("ALIGN", (0, 0), (-1, -1), "CENTER"),
                           ("BOX", (0, 0), (0, 0), 0.5, CODE_BORDER),
                           ("TOPPADDING", (0, 0), (-1, -1), 2), ("BOTTOMPADDING", (0, 0), (-1, -1), 2)]))
    return t


def shots_row(items, width=52 * mm):
    cells = [shot(n, c, width) for n, c in items]
    t = Table([cells], colWidths=[CONTENT_W / len(cells)] * len(cells))
    t.setStyle(TableStyle([("ALIGN", (0, 0), (-1, -1), "CENTER"), ("VALIGN", (0, 0), (-1, -1), "TOP")]))
    return [t, Spacer(1, 8)]


def table(data, widths, header=True):
    rows = [[Paragraph(str(c), ParagraphStyle("tc", parent=body, fontSize=9, leading=12, spaceAfter=0,
                                              fontName="Arial-Bold" if (header and i == 0) else "Arial",
                                              textColor=colors.white if (header and i == 0) else DARK))
             for c in r] for i, r in enumerate(data)]
    t = Table(rows, colWidths=widths, repeatRows=1 if header else 0)
    style = [("GRID", (0, 0), (-1, -1), 0.5, CODE_BORDER), ("VALIGN", (0, 0), (-1, -1), "TOP"),
             ("TOPPADDING", (0, 0), (-1, -1), 4), ("BOTTOMPADDING", (0, 0), (-1, -1), 4)]
    if header:
        style.append(("BACKGROUND", (0, 0), (-1, 0), PRIMARY))
    for i in range(1, len(rows)):
        if i % 2 == 0:
            style.append(("BACKGROUND", (0, i), (-1, i), colors.HexColor("#F8F9FC")))
    t.setStyle(TableStyle(style))
    return [t, Spacer(1, 10)]


class Doc(BaseDocTemplate):
    def __init__(self, path):
        super().__init__(str(path), pagesize=A4, leftMargin=MARGIN, rightMargin=MARGIN,
                         topMargin=20 * mm, bottomMargin=18 * mm,
                         title="Tutorial: Aplikasi Pendaftaran Customer dengan Jetpack Compose",
                         author="hendisantika", subject="Android Kotlin Jetpack Compose")
        frame = Frame(self.leftMargin, self.bottomMargin, self.width, self.height, id="f")
        self.addPageTemplates([PageTemplate("cover", [frame], onPage=self.cover_page),
                               PageTemplate("normal", [frame], onPage=self.normal_page)])
        self._h_count = 0

    def afterFlowable(self, f):
        if isinstance(f, Paragraph) and f.style.name == "h1":
            key = "h" + str(abs(hash(f.getPlainText())))
            self.canv.bookmarkPage(key)
            self.canv.addOutlineEntry(f.getPlainText(), key, level=0)
            self.notify("TOCEntry", (0, f.getPlainText(), self.page, key))

    @staticmethod
    def cover_page(c, d):
        c.saveState()
        c.setFillColor(PRIMARY)
        c.rect(0, PAGE_H * 0.45, PAGE_W, PAGE_H * 0.55, fill=1, stroke=0)
        c.restoreState()

    @staticmethod
    def normal_page(c, d):
        c.saveState()
        c.setStrokeColor(CODE_BORDER)
        c.setLineWidth(0.5)
        c.line(MARGIN, PAGE_H - 13 * mm, PAGE_W - MARGIN, PAGE_H - 13 * mm)
        c.setFont("Arial", 8)
        c.setFillColor(MUTED)
        c.drawString(MARGIN, PAGE_H - 11 * mm, "Tutorial Pendaftaran Customer — Kotlin + Jetpack Compose")
        c.drawRightString(PAGE_W - MARGIN, 10 * mm, f"Halaman {d.page}")
        c.restoreState()


story = []

# ---------------- Cover ----------------
cover_title = ParagraphStyle("ct", fontName="Arial-Bold", fontSize=30, leading=36, textColor=colors.white)
cover_sub = ParagraphStyle("cs", fontName="Arial", fontSize=14, leading=20, textColor=colors.HexColor("#D8E2FF"))
story += [Spacer(1, 45 * mm),
          P("TUTORIAL STEP BY STEP", ParagraphStyle("ck", fontName="Arial-Bold", fontSize=11, textColor=colors.HexColor("#ADC6FF"), spaceAfter=10)),
          P("Membuat Aplikasi Pendaftaran Customer", cover_title),
          P("dengan Kotlin &amp; Jetpack Compose (UI Only)", cover_sub),
          Spacer(1, 50 * mm)]
cover_row = Table([[shot("01_step1.png", "Step 1", 40 * mm), shot("07_step2_filled.png", "Step 2", 40 * mm),
                    shot("08_step3_filled.png", "Step 3", 40 * mm), shot("11_success_bottom.png", "Sukses", 40 * mm)]],
                  colWidths=[CONTENT_W / 4] * 4)
cover_row.setStyle(TableStyle([("ALIGN", (0, 0), (-1, -1), "CENTER")]))
story += [cover_row, Spacer(1, 10 * mm),
          P("Penulis: hendisantika &nbsp;&nbsp;|&nbsp;&nbsp; Desember 2026 &nbsp;&nbsp;|&nbsp;&nbsp; Proyek: CustomerRegistration",
            ParagraphStyle("cf", parent=body, textColor=MUTED, alignment=TA_CENTER))]

from reportlab.platypus.doctemplate import NextPageTemplate
story += [NextPageTemplate("normal"), PageBreak()]

# ---------------- TOC ----------------
story.append(P("Daftar Isi", ParagraphStyle("tocT", parent=h1)))
toc = TableOfContents()
toc.levelStyles = [toc_l0]
toc.dotsMinLevel = 0
story += [toc, PageBreak()]

# ---------------- Pendahuluan ----------------
story.append(P("1. Pendahuluan", h1))
story.append(P("Tutorial ini membimbing Anda membuat aplikasi Android <b>pendaftaran customer</b> menggunakan "
               "<b>Kotlin</b> dan <b>Jetpack Compose</b> dengan Material 3. Fokusnya adalah <b>UI saja</b>: "
               "belum ada backend, database, maupun API. Data disimpan di state Compose dan proses kirim disimulasikan."))
story.append(P("Fitur yang akan dibuat", h2))
story += bullets([
    "Form pendaftaran <b>multi-step (wizard) 3 langkah</b>: Data Pribadi, Kontak &amp; Alamat, dan Akun.",
    "<b>Step indicator</b> beranimasi dan transisi slide antar langkah.",
    "Komponen input reusable: text field berikon, password dengan tombol show/hide, dropdown, date picker, dan radio group.",
    "<b>Validasi per langkah</b> (NIK 16 digit, email, nomor HP, usia minimal 17 tahun, password kuat, dll).",
    "Indikator <b>kekuatan password</b>.",
    "Dropdown <b>Provinsi → Kota</b> yang saling bergantung.",
    "State tetap aman saat <b>rotasi layar</b> (rememberSaveable + Saver).",
    "Layar <b>sukses</b> dengan ringkasan data dan NIK yang disamarkan.",
])
story.append(P("Prasyarat", h2))
story += table([
    ["Kebutuhan", "Versi yang dipakai di tutorial"],
    ["Android Studio", "Versi terbaru (mendukung AGP 9.x)"],
    ["JDK", "21 atau lebih baru (dikelola Gradle toolchain)"],
    ["Android SDK", "compileSdk / targetSdk 37, minSdk 35"],
    ["Android Gradle Plugin", "9.5.3"],
    ["Kotlin", "2.2.10 (plugin Compose compiler)"],
    ["Compose BOM", "2026.02.01 (Material 3 1.4.x)"],
    ["Gradle", "9.6.0"],
], [55 * mm, CONTENT_W - 55 * mm])
story += note("Pengetahuan dasar Kotlin (data class, lambda, extension function) akan sangat membantu. "
              "Tidak perlu pengalaman Compose sebelumnya; setiap konsep dijelaskan saat dipakai.")

story.append(P("Gambaran alur aplikasi", h2))
story += table([
    ["Langkah", "Isi form", "Validasi utama"],
    ["1. Data Pribadi", "Nama lengkap, NIK, tempat lahir, tanggal lahir, jenis kelamin", "NIK 16 digit, usia ≥ 17 tahun"],
    ["2. Kontak & Alamat", "Email, nomor HP, alamat, provinsi, kota, kode pos", "Format email, HP diawali 08, kode pos 5 digit"],
    ["3. Akun", "Username, password, konfirmasi, newsletter, syarat & ketentuan", "Password ≥ 8 karakter huruf+angka, harus setuju S&K"],
    ["Sukses", "Ringkasan data + tombol daftar customer lain", "—"],
], [35 * mm, 75 * mm, CONTENT_W - 110 * mm])
story.append(PageBreak())

# ---------------- Step 1 ----------------
story.append(P("2. Langkah 1 — Membuat Proyek Baru", h1))
story += bullets([
    "Buka Android Studio, pilih <b>File → New → New Project</b>.",
    "Pilih template <b>Empty Activity</b> (template Compose), klik <b>Next</b>.",
    "Isi <b>Name</b>: <font face='Mono'>CustomerRegistration</font>.",
    "Isi <b>Package name</b>: <font face='Mono'>id.my.jvm.customerregistration</font>.",
    "<b>Minimum SDK</b>: API 35. <b>Build configuration language</b>: Kotlin DSL (build.gradle.kts).",
    "Klik <b>Finish</b> dan tunggu Gradle sync selesai.",
])
story.append(P("Ganti nama aplikasi di <font face='Mono'>res/values/strings.xml</font>:"))
story += src("app/src/main/res/values/strings.xml")
story += note("Template Empty Activity juga membuat folder <font face='Mono'>ui/theme</font> berisi Color.kt, Theme.kt dan Type.kt. "
              "Di tutorial ini ketiganya digabung menjadi satu file Theme.kt (Langkah 5), jadi Color.kt dan Type.kt boleh dihapus.")

# ---------------- Step 2 ----------------
story.append(P("3. Langkah 2 — Konfigurasi Gradle", h1))
story.append(P("Proyek memakai <b>version catalog</b> (<font face='Mono'>gradle/libs.versions.toml</font>) agar versi library terpusat. "
               "Cukup library bawaan template Compose; kita <b>tidak</b> menambah dependency lain (ikon dibuat sebagai vector drawable)."))
story += src("gradle/libs.versions.toml")
story.append(P("Konfigurasi modul app:"))
story += src("app/build.gradle.kts")
story.append(P("Poin penting:", h2))
story += bullets([
    "<font face='Mono'>buildFeatures { compose = true }</font> mengaktifkan Jetpack Compose.",
    "Plugin <font face='Mono'>kotlin-compose</font> adalah Compose compiler yang kini menyatu dengan Kotlin 2.x.",
    "<font face='Mono'>platform(libs.androidx.compose.bom)</font>: BOM menyelaraskan versi semua library Compose, "
    "sehingga library <font face='Mono'>ui</font>, <font face='Mono'>material3</font>, dll tidak perlu diberi versi satu per satu.",
])
story += note("Material 3 versi 1.4 ke atas tidak lagi membawa library <font face='Mono'>material-icons</font>. "
              "Karena itu ikon dibuat sendiri di folder drawable (Langkah 4) sehingga APK tetap ramping.", "warn")

# ---------------- Step 3 ----------------
story.append(P("4. Langkah 3 — Struktur Folder", h1))
story.append(P("Buat package berikut di dalam <font face='Mono'>app/src/main/java/id/my/jvm/customerregistration</font>. "
               "Pemisahan ini membuat kode mudah dirawat ketika nanti ditambah ViewModel atau backend."))
story += code_block("""CustomerRegistration/
├── gradle/libs.versions.toml
├── app/build.gradle.kts
└── app/src/main/
    ├── AndroidManifest.xml
    ├── res/drawable/            ← ikon vector (ic_person.xml, ic_email.xml, ...)
    └── java/id/my/jvm/customerregistration/
        ├── MainActivity.kt                  ← entry point
        ├── data/
        │   └── CustomerForm.kt              ← model form + validasi + Saver
        └── ui/
            ├── theme/Theme.kt               ← warna, tipografi, MaterialTheme
            ├── components/FormComponents.kt ← komponen input reusable
            └── registration/
                ├── RegistrationScreen.kt    ← wizard, navigasi step, submit
                ├── RegistrationSteps.kt     ← isi form tiap langkah
                └── SuccessScreen.kt         ← layar sukses""")
story += table([
    ["Lapisan", "Tanggung jawab"],
    ["data", "Bentuk data form, aturan validasi, dan cara menyimpan state (tanpa kode UI)."],
    ["ui/components", "Komponen kecil yang bisa dipakai ulang di layar mana saja."],
    ["ui/registration", "Layar-layar fitur pendaftaran yang menyusun komponen."],
    ["ui/theme", "Identitas visual aplikasi (Material 3 color scheme &amp; typography)."],
], [40 * mm, CONTENT_W - 40 * mm])

# ---------------- Step 4 ----------------
story.append(P("5. Langkah 4 — Menyiapkan Ikon (Vector Drawable)", h1))
story.append(P("Buat ikon dengan <b>klik kanan res/drawable → New → Vector Asset → Clip Art</b>, lalu pilih ikon Material. "
               "Atau buat file XML manual seperti contoh berikut:"))
story += src("app/src/main/res/drawable/ic_person.xml")
story.append(P("Daftar ikon yang dibutuhkan:"))
story += table([
    ["File", "Dipakai untuk", "File", "Dipakai untuk"],
    ["ic_person", "Nama lengkap", "ic_lock", "Password"],
    ["ic_badge", "NIK", "ic_visibility / _off", "Tampil/sembunyi password"],
    ["ic_place", "Tempat lahir, provinsi, kota", "ic_account_circle", "Username"],
    ["ic_calendar", "Tanggal lahir", "ic_arrow_back", "Tombol kembali"],
    ["ic_email", "Email", "ic_check", "Step selesai"],
    ["ic_phone", "Nomor HP", "ic_check_circle", "Layar sukses"],
    ["ic_home", "Alamat, kode pos", "ic_arrow_drop_down", "(cadangan dropdown)"],
], [32 * mm, CONTENT_W / 2 - 32 * mm, 38 * mm, CONTENT_W / 2 - 38 * mm])
story += note("<font face='Mono'>android:fillColor</font> boleh hitam, karena komponen <font face='Mono'>Icon</font> di Compose "
              "otomatis mewarnai ulang (tint) sesuai warna tema.")

# ---------------- Step 5 ----------------
story.append(PageBreak())
story.append(P("6. Langkah 5 — Membuat Theme", h1))
story.append(P("Theme mendefinisikan palet warna terang/gelap dan tipografi. Semua komponen Material 3 membaca nilai ini lewat "
               "<font face='Mono'>MaterialTheme.colorScheme</font> dan <font face='Mono'>MaterialTheme.typography</font>."))
story += src("app/src/main/java/id/my/jvm/customerregistration/ui/theme/Theme.kt")
story += bullets([
    "<b>lightColorScheme / darkColorScheme</b>: cukup isi warna utama, sisanya diturunkan otomatis oleh Material 3.",
    "<b>dynamicColor</b>: jika true, warna mengikuti wallpaper (Android 12+). Default false agar brand konsisten.",
    "<b>isSystemInDarkTheme()</b> membuat aplikasi otomatis mengikuti mode gelap perangkat.",
])

# ---------------- Step 6 ----------------
story.append(PageBreak())
story.append(P("7. Langkah 6 — Model Data &amp; Validasi", h1))
story.append(P("Seluruh isi form disimpan dalam satu <b>data class immutable</b> <font face='Mono'>CustomerForm</font>. "
               "Setiap perubahan input membuat salinan baru lewat <font face='Mono'>copy()</font>, sehingga Compose tahu kapan harus "
               "menggambar ulang (recomposition)."))
story += src("app/src/main/java/id/my/jvm/customerregistration/data/CustomerForm.kt")
story.append(P("Penjelasan", h2))
story += bullets([
    "<b>enum Field</b> dipakai sebagai key map error: <font face='Mono'>Map&lt;Field, String&gt;</font>. Kosong berarti valid.",
    "<b>validateStep(step, form)</b> hanya memvalidasi field milik langkah aktif, sehingga user tidak dihalangi oleh field langkah lain.",
    "<b>buildMap { put(...) }</b> membuat kode validasi ringkas dan mudah dibaca.",
    "<b>Saver</b> (listSaver) mengubah objek menjadi list tipe sederhana agar bisa disimpan ke Bundle; "
    "inilah yang membuat isian form <b>tidak hilang saat layar diputar</b>.",
    "Tanggal disimpan sebagai <font face='Mono'>Long</font> (epoch millis, UTC) karena itulah format yang dipakai DatePicker Material 3.",
])

# ---------------- Step 7 ----------------
story.append(PageBreak())
story.append(P("8. Langkah 7 — Komponen Form Reusable", h1))
story.append(P("Daripada menulis <font face='Mono'>OutlinedTextField</font> berulang-ulang dengan konfigurasi yang sama, kita bungkus menjadi "
               "komponen kecil. Semua komponen bersifat <b>stateless</b>: menerima <font face='Mono'>value</font> dan mengirim perubahan "
               "lewat callback (pola <b>state hoisting</b>)."))
story += table([
    ["Komponen", "Fungsi"],
    ["AppTextField", "Text field berikon, pesan error, penghitung karakter (maxLength), pilihan keyboard."],
    ["PasswordField", "Field password dengan tombol mata untuk show/hide."],
    ["DropdownField", "ExposedDropdownMenuBox read-only untuk Provinsi dan Kota."],
    ["DateField", "Field yang membuka DatePickerDialog; tanggal di masa depan diblokir."],
    ["RadioGroupField", "Grup radio button yang aksesibel (selectableGroup + Role.RadioButton)."],
    ["StepIndicator", "Lingkaran bernomor + garis penghubung, berubah menjadi centang saat selesai."],
    ["PasswordStrengthIndicator", "Progress bar berwarna: Lemah / Sedang / Kuat / Sangat kuat."],
    ["SectionTitle", "Judul dan subjudul tiap langkah."],
], [48 * mm, CONTENT_W - 48 * mm])
story += src("app/src/main/java/id/my/jvm/customerregistration/ui/components/FormComponents.kt")
story.append(P("Catatan teknis", h2))
story += bullets([
    "<b>DateField</b>: OutlinedTextField yang <font face='Mono'>readOnly</font> tidak meneruskan klik, jadi ditambahkan Box transparan "
    "(<font face='Mono'>matchParentSize().clickable</font>) di atasnya untuk membuka dialog.",
    "<b>SelectableDates</b> membatasi tanggal maksimal hari ini.",
    "<b>menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)</b> adalah API terbaru Material 3 untuk dropdown yang tidak bisa diketik.",
    "<b>animateColorAsState</b> membuat warna lingkaran step berubah halus.",
])

# ---------------- Step 8 ----------------
story.append(PageBreak())
story.append(P("9. Langkah 8 — Isi Form Tiap Langkah", h1))
story.append(P("File ini berisi tiga composable: <font face='Mono'>PersonalInfoStep</font>, <font face='Mono'>ContactAddressStep</font>, "
               "dan <font face='Mono'>AccountStep</font>. Ketiganya menerima <font face='Mono'>form</font>, <font face='Mono'>errors</font>, "
               "dan callback <font face='Mono'>onChange</font>."))
story += src("app/src/main/java/id/my/jvm/customerregistration/ui/registration/RegistrationSteps.kt")
story.append(P("Hal yang perlu diperhatikan", h2))
story += bullets([
    "<b>Filter input</b>: NIK, HP, dan kode pos hanya menerima angka (<font face='Mono'>filter(Char::isDigit)</font>).",
    "<b>Dropdown bergantung</b>: saat provinsi berubah, kota dikosongkan; dropdown kota nonaktif sampai provinsi dipilih.",
    "<b>Row + weight</b>: Kota dan Kode Pos diletakkan sejajar dengan perbandingan lebar 1.4 : 1.",
    "<b>buildAnnotatedString</b> mewarnai teks \"Syarat &amp; Ketentuan\" dan \"Kebijakan Privasi\".",
])

# ---------------- Step 9 ----------------
story.append(PageBreak())
story.append(P("10. Langkah 9 — Layar Utama (Wizard)", h1))
story.append(P("<font face='Mono'>RegistrationScreen</font> adalah pemilik state. Di sinilah form, nomor langkah, status submit, dan "
               "tampilan error dikelola."))
story += src("app/src/main/java/id/my/jvm/customerregistration/ui/registration/RegistrationScreen.kt")
story.append(P("Alur logika tombol Lanjut / Daftar", h2))
story += table([
    ["Kondisi", "Yang terjadi"],
    ["Langkah aktif masih ada error", "showErrors = true, pesan merah muncul di bawah field yang salah."],
    ["Valid & bukan langkah terakhir", "step++, konten bergeser dengan animasi slide."],
    ["Valid & langkah terakhir", "submitting = true, tombol menampilkan loading 1,5 detik (simulasi)."],
    ["Simulasi selesai", "submitted = true, tampil SuccessScreen."],
    ["Tombol Kembali / back sistem", "step--, error disembunyikan (BackHandler)."],
], [58 * mm, CONTENT_W - 58 * mm])
story += bullets([
    "<b>rememberSaveable</b> untuk form, step, dan submitted agar bertahan saat rotasi; <b>remember</b> untuk state sementara.",
    "<b>AnimatedContent</b> + <font face='Mono'>slideInHorizontally</font>: arah animasi mengikuti maju/mundur.",
    "<b>imePadding()</b> pada bottom bar membuat tombol naik di atas keyboard.",
    "<b>LaunchedEffect(submitting)</b> menjalankan coroutine <font face='Mono'>delay</font> untuk meniru panggilan API.",
])
story += note("Saat backend siap, ganti blok <font face='Mono'>LaunchedEffect</font> dengan pemanggilan repository/ViewModel. "
              "UI lainnya tidak perlu diubah.")

# ---------------- Step 10 ----------------
story.append(PageBreak())
story.append(P("11. Langkah 10 — Layar Sukses", h1))
story.append(P("Setelah pendaftaran, tampilkan konfirmasi dengan ikon beranimasi (efek pegas) dan ringkasan data."))
story += src("app/src/main/java/id/my/jvm/customerregistration/ui/registration/SuccessScreen.kt")
story += bullets([
    "<b>animateFloatAsState + spring</b> memberi efek ikon membesar memantul saat layar muncul.",
    "<b>maskNik()</b> menyamarkan NIK (3273********0001) untuk melindungi data pribadi.",
    "Tombol <b>Daftarkan Customer Lain</b> mereset form ke kondisi awal.",
])

# ---------------- Step 11 ----------------
story.append(P("12. Langkah 11 — MainActivity", h1))
story.append(P("Terakhir, pasang layar di <font face='Mono'>MainActivity</font>. <font face='Mono'>enableEdgeToEdge()</font> membuat konten "
               "menggambar hingga ke bawah status bar sehingga warna top bar menyatu."))
story += src("app/src/main/java/id/my/jvm/customerregistration/MainActivity.kt")
story.append(P("Pastikan <font face='Mono'>AndroidManifest.xml</font> memakai <font face='Mono'>windowSoftInputMode=\"adjustResize\"</font> "
               "agar layout menyesuaikan saat keyboard muncul:"))
story += src("app/src/main/AndroidManifest.xml")

# ---------------- Step 12 ----------------
story.append(PageBreak())
story.append(P("13. Langkah 12 — Build &amp; Menjalankan Aplikasi", h1))
story.append(P("Dari Android Studio cukup klik tombol <b>Run</b> (ikon segitiga hijau). Atau lewat terminal:"))
story += code_block("""# build APK debug
./gradlew :app:assembleDebug

# install ke emulator / HP yang terhubung
./gradlew :app:installDebug

# atau manual dengan adb
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n id.my.jvm.customerregistration/.MainActivity""")
story.append(P("Mencoba alur pendaftaran", h2))
story.append(P("<b>a. Data Pribadi.</b> Tekan <b>Lanjut</b> saat form masih kosong untuk melihat validasi bekerja. "
               "Pilih tanggal lahir lewat date picker, lalu lengkapi semua field."))
story += shots_row([("01_step1.png", "Form awal langkah 1"),
                    ("02_step1_error.png", "Validasi saat field kosong"),
                    ("03_datepicker.png", "Date picker tanggal lahir")])
story += shots_row([("04_step1_filled.png", "Langkah 1 terisi lengkap"),
                    ("05_step2.png", "Langkah 2 (step 1 jadi centang)"),
                    ("06_province.png", "Dropdown provinsi")])
story.append(P("<b>b. Kontak &amp; Alamat, lalu Akun.</b> Pilih provinsi agar dropdown kota aktif. Di langkah akun, perhatikan "
               "indikator kekuatan password berubah saat mengetik. Centang syarat &amp; ketentuan, lalu tekan <b>Daftar Sekarang</b>."))
story += shots_row([("07_step2_filled.png", "Langkah 2 terisi"),
                    ("08_step3_filled.png", "Langkah 3 + kekuatan password"),
                    ("11_success_bottom.png", "Layar sukses + ringkasan")])
story += note("Coba putar layar emulator di tengah pengisian: data tetap ada berkat rememberSaveable dan CustomerForm.Saver.")

# ---------------- Konsep ----------------
story.append(PageBreak())
story.append(P("14. Rangkuman Konsep Jetpack Compose", h1))
story += table([
    ["Konsep", "Dipakai di", "Inti"],
    ["State hoisting", "Semua komponen form", "Komponen menerima value + callback; state dimiliki parent (RegistrationScreen)."],
    ["remember vs rememberSaveable", "RegistrationScreen", "remember hilang saat rotasi; rememberSaveable disimpan ke Bundle."],
    ["Saver kustom", "CustomerForm.Saver", "Mengajari Compose cara menyimpan objek yang bukan tipe primitif."],
    ["Immutable state + copy()", "onChange(form.copy(...))", "Perubahan selalu objek baru sehingga recomposition dapat dideteksi."],
    ["Side effect", "LaunchedEffect", "Menjalankan coroutine yang terikat lifecycle composable."],
    ["Animasi", "AnimatedContent, animate*AsState", "Animasi deklaratif cukup dengan mengganti nilai target."],
    ["Scaffold", "RegistrationScreen", "Kerangka layar: topBar, bottomBar, dan padding konten."],
    ["Modifier", "Di semua tempat", "Rantai dekorasi: ukuran, padding, klik, background, dsb. Urutan berpengaruh."],
    ["Aksesibilitas", "RadioGroupField, Icon", "selectableGroup, Role, contentDescription untuk pembaca layar."],
], [42 * mm, 45 * mm, CONTENT_W - 87 * mm])

story.append(P("15. Pengembangan Selanjutnya", h1))
story += bullets([
    "<b>ViewModel + StateFlow</b>: pindahkan state dan validasi dari composable ke ViewModel (library lifecycle-viewmodel-compose).",
    "<b>Retrofit / Ktor</b>: kirim data ke REST API backend (misalnya Spring Boot) menggantikan simulasi delay.",
    "<b>Room</b>: simpan draft pendaftaran secara lokal agar bisa dilanjutkan nanti.",
    "<b>Navigation Compose</b>: jadikan setiap langkah dan layar sukses sebagai route terpisah.",
    "<b>Hilt</b>: dependency injection untuk repository dan ViewModel.",
    "<b>Upload foto KTP</b> dengan Photo Picker dan kamera.",
    "<b>UI test</b> menggunakan <font face='Mono'>createComposeRule()</font> untuk menguji validasi dan alur wizard.",
    "<b>Lokalisasi</b>: pindahkan semua teks ke strings.xml agar mendukung banyak bahasa.",
])
story.append(Spacer(1, 10))
story.append(P("Selamat mencoba! — <i>hendisantika</i>", ParagraphStyle("end", parent=body, alignment=TA_CENTER, textColor=MUTED)))

doc = Doc(OUT)
doc.multiBuild(story)
print("OK", OUT)
