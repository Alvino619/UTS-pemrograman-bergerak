#!/usr/bin/env bash
#
# Helper menjalankan emulator & aplikasi SmartAI Assistant dari terminal,
# tanpa membuka Android Studio.
#
# Pemakaian:
#   ./scripts/android.sh devices           perangkat yang terhubung (emulator + HP fisik)
#   ./scripts/android.sh avds              daftar AVD yang tersedia (emulator saja)
#   ./scripts/android.sh start [nama-avd]  nyalakan emulator lalu tunggu sampai siap
#   ./scripts/android.sh install           build + pasang APK debug
#   ./scripts/android.sh launch            buka aplikasi di perangkat yang aktif
#   ./scripts/android.sh run [target]      pasang + jalankan aplikasi (alur paling sering dipakai)
#   ./scripts/android.sh log               logcat khusus aplikasi ini
#   ./scripts/android.sh stop              matikan emulator
#
# [target] pada `run` boleh berupa:
#   • nama AVD          → emulatornya dinyalakan dulu, mis. run Pixel_6a
#   • serial HP fisik   → langsung dipasang ke HP itu, mis. run R5CN20T1Q6L
#   • nama model HP     → sama, mis. run SM_G986U1
#   • dikosongkan       → pakai perangkat yang sedang tersambung; kalau tidak ada,
#                         AVD pertama dinyalakan otomatis
#
# `start` khusus emulator, jadi hanya menerima nama AVD.

set -euo pipefail

ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
EMULATOR="$ANDROID_HOME/emulator/emulator"
ADB="$ANDROID_HOME/platform-tools/adb"

PACKAGE="com.smartai.assistant"
LAUNCH_ACTIVITY=".ui.splash.SplashActivity"   # activity LAUNCHER, lihat AndroidManifest.xml

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
EMULATOR_LOG="${TMPDIR:-/tmp}/smartai-emulator.log"

# ── Utilitas ────────────────────────────────────────────────────────────────

die() { printf '\033[31m✗ %s\033[0m\n' "$*" >&2; exit 1; }
info() { printf '\033[36m▶ %s\033[0m\n' "$*"; }
ok() { printf '\033[32m✓ %s\033[0m\n' "$*"; }

check_sdk() {
  [ -x "$EMULATOR" ] || die "emulator tidak ditemukan di $EMULATOR — pasang lewat SDK Manager."
  [ -x "$ADB" ] || die "adb tidak ditemukan di $ADB — pasang paket platform-tools."
}

# Nama AVD: argumen > $ANDROID_AVD > AVD pertama yang terdaftar
resolve_avd() {
  local requested="${1:-${ANDROID_AVD:-}}"
  local available
  available="$("$EMULATOR" -list-avds)"

  [ -n "$available" ] || die "Belum ada AVD. Buat dulu lewat Android Studio (Device Manager) atau avdmanager."

  if [ -z "$requested" ]; then
    head -n 1 <<<"$available"
    return
  fi

  grep -qx "$requested" <<<"$available" || die_unknown_target "$requested"
  echo "$requested"
}

is_known_avd() {
  "$EMULATOR" -list-avds | grep -qx "$1"
}

# Mencocokkan argumen dengan perangkat yang sedang tersambung — boleh berupa
# serial ("R5CN20T1Q6L") maupun nama model ("SM_G986U1"), karena keduanya
# sama-sama muncul di output `devices` dan wajar dipakai orang.
# Mencetak serial-nya bila cocok.
find_connected_serial() {
  local needle="$1"
  "$ADB" devices -l | sed 1d | awk -v needle="$needle" '
    $2 != "device" { next }
    {
      model = ""
      for (i = 1; i <= NF; i++) if ($i ~ /^model:/) { model = substr($i, 7) }
      if ($1 == needle || model == needle) { print $1; exit }
    }'
}

# Pesan galat tunggal yang menampilkan SEMUA target sah — AVD maupun perangkat
# yang tersambung — supaya tidak perlu menebak perintah mana yang menerima apa.
die_unknown_target() {
  local requested="$1"
  local avds devices
  avds="$("$EMULATOR" -list-avds | sed 's/^/  • /')"
  devices="$("$ADB" devices -l | sed 1d | grep -v '^[[:space:]]*$' | awk '$2 == "device" { print "  • " $1 }' || true)"

  die "Target '$requested' tidak dikenali."$'\n\n'\
"AVD (emulator) yang bisa dinyalakan:"$'\n'"$avds"$'\n\n'\
"Perangkat yang sudah tersambung:"$'\n'"${devices:-  (tidak ada)}"
}

# Daftar serial perangkat yang siap dipakai (status "device", bukan "offline"/"unauthorized").
online_serials() {
  "$ADB" devices | awk '$2 == "device" { print $1 }'
}

# Ada perangkat apa pun (emulator ATAU HP fisik) yang online?
device_online() {
  [ -n "$(online_serials)" ]
}

# Khusus emulator — serial-nya selalu berawalan "emulator-".
# Dibedakan dari device_online() supaya HP yang tercolok USB tidak membuat
# perintah `start` mengira emulator sudah menyala.
emulator_online() {
  online_serials | grep -q '^emulator-'
}

# Serial emulator yang sedang aktif (mis. "emulator-5554"). Dipakai agar perintah
# adb selalu menyasar emulator, bukan HP yang kebetulan tercolok USB.
emulator_serial() {
  "$ADB" devices | awk '$1 ~ /^emulator-/ { print $1; exit }'
}

# Menghentikan perintah bila tidak ada perangkat, atau bila ada lebih dari satu
# tanpa penunjukan yang jelas — adb/gradle akan gagal dengan pesan yang
# membingungkan kalau targetnya ambigu.
require_single_target() {
  local serials count
  serials="$(online_serials)"
  count="$(printf '%s\n' "$serials" | grep -c . || true)"

  [ "$count" -gt 0 ] || die "Tidak ada perangkat aktif. Jalankan dulu: ./scripts/android.sh start"

  if [ "$count" -gt 1 ] && [ -z "${ANDROID_SERIAL:-}" ]; then
    die "Ada $count perangkat terhubung — tentukan targetnya lewat ANDROID_SERIAL, contoh:"$'\n'\
"  ANDROID_SERIAL=$(printf '%s\n' "$serials" | head -n1) ./scripts/android.sh install"$'\n\n'\
"Perangkat yang terhubung:"$'\n'"$(printf '%s\n' "$serials" | sed 's/^/  • /')"
  fi
}

# ── Perintah ────────────────────────────────────────────────────────────────

cmd_avds() {
  check_sdk
  info "AVD yang tersedia (emulator saja — HP fisik lihat: ./scripts/android.sh devices):"
  "$EMULATOR" -list-avds | sed 's/^/  • /'
}

# Perangkat yang BENAR-BENAR terhubung sekarang: emulator yang menyala + HP fisik.
# Berbeda dari `avds` yang hanya mendaftar konfigurasi emulator, terpakai atau tidak.
cmd_devices() {
  check_sdk

  local lines
  lines="$("$ADB" devices -l | sed 1d | grep -v '^[[:space:]]*$' || true)"

  if [ -z "$lines" ]; then
    info "Tidak ada perangkat terhubung."
    cat <<'EOF'

  Kalau HP tidak muncul, periksa berurutan:
    1. Kabelnya kabel DATA, bukan kabel charge-only.
    2. Opsi Pengembang aktif: Setelan → Tentang ponsel → ketuk "Nomor bentukan" 7x.
    3. USB debugging aktif: Setelan → Opsi pengembang → Debugging USB.
    4. Di layar HP muncul dialog "Izinkan USB debugging?" → centang "Selalu izinkan" → OK.
    5. Mode koneksi USB diubah dari "Hanya mengisi daya" ke "Transfer file (MTP)".
    6. Masih belum? segarkan server adb:  adb kill-server && adb devices
EOF
    return
  fi

  info "Perangkat terhubung:"
  while IFS= read -r line; do
    local serial state model kind
    serial="$(awk '{print $1}' <<<"$line")"
    state="$(awk '{print $2}' <<<"$line")"
    model="$(grep -o 'model:[^ ]*' <<<"$line" | cut -d: -f2 || true)"

    case "$serial" in
      emulator-*) kind="emulator" ;;
      *)          kind="HP fisik" ;;
    esac

    case "$state" in
      device)       printf '  • %-16s %-10s %-22s siap dipakai\n' "$serial" "$kind" "${model:-?}" ;;
      unauthorized) printf '  • %-16s %-10s %-22s BELUM DIIZINKAN — cek dialog di layar HP\n' "$serial" "$kind" "${model:-?}" ;;
      offline)      printf '  • %-16s %-10s %-22s offline — cabut/colok ulang atau adb kill-server\n' "$serial" "$kind" "${model:-?}" ;;
      *)            printf '  • %-16s %-10s %-22s status: %s\n' "$serial" "$kind" "${model:-?}" "$state" ;;
    esac
  done <<<"$lines"

  # Perintah berikutnya butuh target tunggal; tampilkan cara menunjuknya.
  if [ "$(grep -c . <<<"$lines")" -gt 1 ]; then
    printf '\n'
    info "Lebih dari satu perangkat — tunjuk targetnya saat menjalankan perintah lain:"
    printf '  ANDROID_SERIAL=%s ./scripts/android.sh run\n' "$(online_serials | head -n1)"
  fi
}

cmd_start() {
  check_sdk

  # `start` khusus emulator. Kalau yang diberikan justru HP yang sudah tersambung,
  # jelaskan bahwa tidak ada yang perlu "dinyalakan" — langsung arahkan ke `run`.
  local serial
  serial="$(find_connected_serial "${1:-}")"
  if [ -n "${1:-}" ] && [ -n "$serial" ]; then
    die "'$1' adalah perangkat yang SUDAH tersambung, bukan AVD — tidak perlu dinyalakan."$'\n\n'\
"Langsung pasang & jalankan aplikasinya:"$'\n'"  ./scripts/android.sh run $1"
  fi

  if emulator_online; then
    ok "Emulator sudah berjalan — tidak perlu dinyalakan lagi."
    return
  fi

  local avd
  avd="$(resolve_avd "${1:-}")"

  # Cold boot (-no-snapshot-load) dipakai sebagai default karena snapshot
  # 'default_boot' gampang basi setelah update emulator/system image, dan
  # kegagalan memuatnya membuat perangkat berstatus "offline" cukup lama.
  # Ingin boot cepat lewat snapshot? jalankan: SMARTAI_EMU_SNAPSHOT=1 ... start
  local boot_args=(-no-snapshot-load)
  if [ "${SMARTAI_EMU_SNAPSHOT:-0}" = "1" ]; then
    boot_args=()
    info "Mode snapshot aktif — boot lebih cepat, tapi bisa gagal bila snapshot basi."
  fi

  info "Menyalakan emulator: $avd"

  # nohup + & + disown: emulator dilepas dari terminal ini, jadi tetap hidup
  # meski jendela terminal/task VSCode ditutup. Lognya dialihkan ke berkas
  # supaya tidak mengotori output.
  nohup "$EMULATOR" -avd "$avd" -netdelay none -netspeed full "${boot_args[@]}" \
    >"$EMULATOR_LOG" 2>&1 &
  disown 2>/dev/null || true

  info "Menunggu perangkat terdeteksi…"
  "$ADB" wait-for-device

  # wait-for-device hanya menunggu adb terhubung; Android-nya sendiri masih booting.
  # sys.boot_completed = 1 menandakan sistem benar-benar siap menerima perintah.
  # wait-for-device hanya menunggu adb terhubung; Android-nya sendiri masih booting.
  # Perangkat juga sempat berstatus "offline" di tengah proses, jadi kegagalan
  # getprop diabaikan dan dicoba lagi sampai batas waktu.
  info "Menunggu proses boot selesai… (cold boot bisa 1–2 menit)"
  local waited=0
  until [ "$("$ADB" -s "$(emulator_serial)" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; do
    sleep 3
    waited=$((waited + 3))
    [ "$waited" -lt 300 ] || die "Emulator tidak selesai boot dalam 5 menit. Cek log: $EMULATOR_LOG"
  done

  ok "Emulator siap ($avd)."
}

cmd_install() {
  check_sdk
  require_single_target

  info "Build + pasang APK debug…"
  (cd "$PROJECT_DIR" && ./gradlew installDebug)
  ok "APK terpasang."
}

cmd_launch() {
  check_sdk
  require_single_target

  # Kurung kurawal wajib: karakter "…" langsung menempel ke nama variabel,
  # dan tanpa pembatas bash membacanya sebagai variabel "PACKAGE…" yang tidak ada.
  info "Membuka ${PACKAGE}…"
  "$ADB" shell am start -n "$PACKAGE/$PACKAGE$LAUNCH_ACTIVITY" >/dev/null
  ok "Aplikasi dijalankan."
}

# `run` menerima APA SAJA sebagai target: nama AVD, serial HP, atau nama model.
#   • target berupa perangkat yang sudah tersambung → langsung install + launch
#   • target berupa nama AVD                        → nyalakan emulatornya dulu
#   • tanpa target                                  → pakai perangkat yang ada;
#     kalau belum ada satu pun, nyalakan AVD default
cmd_run() {
  check_sdk
  local target="${1:-}"
  local serial=""

  if [ -n "$target" ]; then
    serial="$(find_connected_serial "$target")"

    if [ -n "$serial" ]; then
      info "Target: perangkat tersambung ($target)"
    elif is_known_avd "$target"; then
      cmd_start "$target"
      serial="$(emulator_serial)"
    else
      die_unknown_target "$target"
    fi
  elif ! device_online; then
    # Belum ada perangkat sama sekali → nyalakan AVD default.
    cmd_start ""
    serial="$(emulator_serial)"
  fi

  # ANDROID_SERIAL dihormati adb maupun Gradle, jadi cukup diset sekali di sini
  # dan seluruh perintah setelahnya otomatis menyasar perangkat yang tepat —
  # penting saat emulator dan HP tersambung bersamaan.
  if [ -n "$serial" ]; then
    export ANDROID_SERIAL="$serial"
  fi

  cmd_install
  cmd_launch
}

cmd_log() {
  check_sdk
  require_single_target

  # --pid membatasi log hanya pada proses aplikasi ini, jadi tidak tercampur log sistem.
  local pid
  pid="$("$ADB" shell pidof -s "$PACKAGE" 2>/dev/null | tr -d '\r' || true)"

  if [ -n "$pid" ]; then
    info "Logcat untuk $PACKAGE (pid $pid). Ctrl+C untuk berhenti."
    "$ADB" logcat --pid="$pid"
  else
    info "Aplikasi belum berjalan — menampilkan log Timber & error saja. Ctrl+C untuk berhenti."
    "$ADB" logcat "*:E" SmartAI:D
  fi
}

cmd_stop() {
  check_sdk
  if emulator_online; then
    info "Mematikan emulator…"
    "$ADB" emu kill >/dev/null 2>&1 || true
    ok "Emulator dimatikan."
  else
    ok "Tidak ada emulator yang berjalan."
  fi
}

# Menampilkan blok komentar di kepala berkas ini sebagai teks bantuan — berhenti
# tepat saat baris komentar habis, jadi tidak ikut mencetak kode di bawahnya.
usage() {
  awk 'NR >= 3 { if (/^#/) { sub(/^# ?/, ""); print } else { exit } }' "${BASH_SOURCE[0]}"
}

# ── Dispatch ────────────────────────────────────────────────────────────────

case "${1:-}" in
  devices) cmd_devices ;;
  avds)    cmd_avds ;;
  start)   cmd_start "${2:-}" ;;
  install) cmd_install ;;
  launch)  cmd_launch ;;
  run)     cmd_run "${2:-}" ;;
  log)     cmd_log ;;
  stop)    cmd_stop ;;
  ""|-h|--help|help) usage ;;
  *) die "Perintah tidak dikenal: $1"$'\n'"$(usage)" ;;
esac
