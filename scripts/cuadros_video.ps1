param([string]$dir,[string]$n,[string]$out,[double]$from,[double]$to,[double]$fps,[int]$h,[switch]$audio)
$ErrorActionPreference="Stop"
Add-Type -AssemblyName System.Runtime.WindowsRuntime
$null=[Windows.Storage.StorageFile,Windows.Storage,ContentType=WindowsRuntime]
$null=[Windows.Storage.StorageFolder,Windows.Storage,ContentType=WindowsRuntime]
$null=[Windows.Media.Editing.MediaClip,Windows.Media.Editing,ContentType=WindowsRuntime]
$null=[Windows.Media.Editing.MediaComposition,Windows.Media.Editing,ContentType=WindowsRuntime]
$null=[Windows.Media.MediaProperties.MediaEncodingProfile,Windows.Media.MediaProperties,ContentType=WindowsRuntime]
$null=[Windows.Media.Transcoding.MediaTranscoder,Windows.Media.Transcoding,ContentType=WindowsRuntime]
$null=[Windows.Graphics.Imaging.ImageStream,Windows.Graphics.Imaging,ContentType=WindowsRuntime]
$m=[System.WindowsRuntimeSystemExtensions].GetMethods()
$op=($m|?{$_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1'})[0]
$ap=($m|?{$_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncActionWithProgress`1'})[0]
function Wait-Op($o,$t){$k=$op.MakeGenericMethod($t).Invoke($null,@($o));$k.Wait();$k.Result}
$f=Wait-Op ([Windows.Storage.StorageFile]::GetFileFromPathAsync("$dir\$n.mp4")) ([Windows.Storage.StorageFile])
if($audio){
 $fo=Wait-Op ([Windows.Storage.StorageFolder]::GetFolderFromPathAsync($dir)) ([Windows.Storage.StorageFolder])
 $d=Wait-Op ($fo.CreateFileAsync("$n.wav",[Windows.Storage.CreationCollisionOption]::ReplaceExisting)) ([Windows.Storage.StorageFile])
 $pr=[Windows.Media.MediaProperties.MediaEncodingProfile]::CreateWav([Windows.Media.MediaProperties.AudioEncodingQuality]::High)
 $t=New-Object Windows.Media.Transcoding.MediaTranscoder
 $r=Wait-Op ($t.PrepareFileTranscodeAsync($f,$d,$pr)) ([Windows.Media.Transcoding.PrepareTranscodeResult])
 $k=$ap.MakeGenericMethod([double]).Invoke($null,@($r.TranscodeAsync()));$k.Wait()
}
$c=Wait-Op ([Windows.Media.Editing.MediaClip]::CreateFromFileAsync($f)) ([Windows.Media.Editing.MediaClip])
$co=New-Object Windows.Media.Editing.MediaComposition
[void][System.Collections.Generic.ICollection[Windows.Media.Editing.MediaClip]].GetMethod("Add").Invoke($co.Clips,@($c))
New-Item -ItemType Directory -Force $out|Out-Null
$i=0
for($t0=$from;$t0 -lt $to;$t0+=1/$fps){
 $im=Wait-Op ($co.GetThumbnailAsync([TimeSpan]::FromSeconds($t0),0,$h,[Windows.Media.Editing.VideoFramePrecision]::NearestFrame)) ([Windows.Graphics.Imaging.ImageStream])
 $s=[System.IO.WindowsRuntimeStreamExtensions]::AsStreamForRead($im)
 $w=[IO.File]::Create("$out\{0:D4}.img" -f $i);$s.CopyTo($w);$w.Close();$s.Dispose();$i++
}
"$n $i cuadros"
