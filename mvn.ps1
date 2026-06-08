$PSScriptRoot = Split-Path -Parent -Path $MyInvocation.MyCommand.Definition
& "$PSScriptRoot\.maven\apache-maven-3.9.6\bin\mvn.cmd" @args
