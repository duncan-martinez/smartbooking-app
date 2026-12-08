# Trae al frente la ventana del emulador Android (la que muestra el telefono).
# Si no la encuentra, no hace nada y termina con codigo 1.
# Se usa solo desde iniciar_app.bat cuando NO hay celular conectado.
# No modifica nada del sistema.

$ErrorActionPreference = 'SilentlyContinue'

Add-Type -Namespace Win -Name Api -MemberDefinition @'
[DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr hWnd);
[DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr hWnd, int nCmdShow);
[DllImport("user32.dll")] public static extern bool BringWindowToTop(IntPtr hWnd);
'@

# La ventana visible del emulador la tiene el proceso qemu-system-x86_64.
$proc = Get-Process -Name 'qemu-system-x86_64', 'emulator' |
    Where-Object { $_.MainWindowHandle -ne 0 } |
    Select-Object -First 1

if (-not $proc) { exit 1 }

[Win.Api]::ShowWindow($proc.MainWindowHandle, 9) | Out-Null   # 9 = SW_RESTORE (por si esta minimizada)
[Win.Api]::BringWindowToTop($proc.MainWindowHandle) | Out-Null
[Win.Api]::SetForegroundWindow($proc.MainWindowHandle) | Out-Null

exit 0
