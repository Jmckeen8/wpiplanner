Compile:
`mvn compile gwt:compile`

Package:
`mvn package`

Clean & Package:
`mvn clean package`

GWT Super Dev Mode:
`mvn gwt:codeserver`
note: must also launch local web server in target dist directory (like `python -m http.server 8080`)

Force Kill Super Dev:
`Get-CimInstance Win32_Process -Filter "Name = 'java.exe'" | Where-Object { $_.CommandLine -like '*CodeServer*' } | ForEach-Object { Stop-Process -Id $_.ProcessId -Force }`

Tested working environment:
* OpenJDK Runtime Environment Temurin-21.0.13.1
* Apache Maven 3.10.3
* GWT 2.13.1