@echo off
IF NOT EXIST BuildTools (
    mkdir BuildTools
)
cd BuildTools
curl -z BuildTools.jar -o BuildTools.jar https://hub.spigotmc.org/jenkins/job/...
set /p Input=Enter the version: || set Input=latest
java -jar BuildTools.jar --rev 1.19.2

git config --global user.email "devcodedred@gmail.com"
git config --global commit.gpgsign true
git config advice.addIgnoredFile false

pause