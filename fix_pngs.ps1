Add-Type -AssemblyName System.Drawing
$folders = @("mipmap-mdpi", "mipmap-hdpi", "mipmap-xhdpi", "mipmap-xxhdpi", "mipmap-xxxhdpi", "mipmap-anydpi-v26")
foreach ($folder in $folders) {
    $files = @("ic_launcher.png", "ic_launcher_round.png")
    foreach ($file in $files) {
        $path = "d:\android-projeler\SpotifyCollab\tubespot\app\src\main\res\$folder\$file"
        if (Test-Path $path) {
            try {
                $bmp = [System.Drawing.Bitmap]::FromFile($path)
                $tempPath = "$path.tmp.png"
                $bmp.Save($tempPath, [System.Drawing.Imaging.ImageFormat]::Png)
                $bmp.Dispose()
                Remove-Item $path -Force
                Rename-Item $tempPath -NewName $file -Force
                Write-Host "Fixed $path"
            } catch {
                Write-Host "Failed to fix $path"
            }
        }
    }
}
