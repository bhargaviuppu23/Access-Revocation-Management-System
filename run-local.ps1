# Set your environment variables in this PowerShell window before running this script.
if (-not $env:MONGODB_URI) { throw "Set MONGODB_URI first." }
if (-not $env:APP_JWT_SECRET -or $env:APP_JWT_SECRET.Length -lt 32) {
    throw "Set APP_JWT_SECRET to a value of at least 32 characters."
}
mvn spring-boot:run
