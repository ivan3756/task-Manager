$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$javafx = Join-Path $root 'lib\javafx'
$lib = Join-Path $root 'lib'
New-Item -ItemType Directory -Force -Path $javafx, $lib | Out-Null
$base = 'https://repo.maven.apache.org/maven2/'
$items = @(
  @{ Path='org/openjfx/javafx-base/21.0.6/javafx-base-21.0.6-win.jar'; Out=(Join-Path $javafx 'javafx-base-21.0.6-win.jar') },
  @{ Path='org/openjfx/javafx-graphics/21.0.6/javafx-graphics-21.0.6-win.jar'; Out=(Join-Path $javafx 'javafx-graphics-21.0.6-win.jar') },
  @{ Path='org/openjfx/javafx-controls/21.0.6/javafx-controls-21.0.6-win.jar'; Out=(Join-Path $javafx 'javafx-controls-21.0.6-win.jar') },
  @{ Path='org/openjfx/javafx-fxml/21.0.6/javafx-fxml-21.0.6-win.jar'; Out=(Join-Path $javafx 'javafx-fxml-21.0.6-win.jar') },
  @{ Path='org/xerial/sqlite-jdbc/3.47.2.0/sqlite-jdbc-3.47.2.0.jar'; Out=(Join-Path $lib 'sqlite-jdbc-3.47.2.0.jar') },
  @{ Path='com/fasterxml/jackson/core/jackson-databind/2.18.2/jackson-databind-2.18.2.jar'; Out=(Join-Path $lib 'jackson-databind-2.18.2.jar') },
  @{ Path='com/fasterxml/jackson/core/jackson-core/2.18.2/jackson-core-2.18.2.jar'; Out=(Join-Path $lib 'jackson-core-2.18.2.jar') },
  @{ Path='com/fasterxml/jackson/core/jackson-annotations/2.18.2/jackson-annotations-2.18.2.jar'; Out=(Join-Path $lib 'jackson-annotations-2.18.2.jar') },
  @{ Path='com/fasterxml/jackson/datatype/jackson-datatype-jsr310/2.18.2/jackson-datatype-jsr310-2.18.2.jar'; Out=(Join-Path $lib 'jackson-datatype-jsr310-2.18.2.jar') },
  @{ Path='org/slf4j/slf4j-api/2.0.16/slf4j-api-2.0.16.jar'; Out=(Join-Path $lib 'slf4j-api-2.0.16.jar') }
)
foreach ($item in $items) {
  if (-not (Test-Path $item.Out)) {
    Write-Host "Downloading $([IO.Path]::GetFileName($item.Out)) ..."
    Invoke-WebRequest -Uri ($base + $item.Path) -OutFile $item.Out
  }
}
Write-Host 'All required libraries are ready.' -ForegroundColor Green
