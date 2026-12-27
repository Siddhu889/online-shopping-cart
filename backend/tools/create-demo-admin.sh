#!/usr/bin/env bash
# Run from backend/ in Git Bash. No credentials are saved in this project.
set +x
set -euo pipefail
[[ -f pom.xml && -f tools/CreateDemoAdmin.java ]] || { echo 'Open the backend folder first.'; exit 1; }
bash ./mvnw -B -ntp compile dependency:build-classpath -Dmdep.outputFile=target/demo-classpath.txt
cp_list=$(tr -d '\r\n' < target/demo-classpath.txt)
[[ "$cp_list" == *spring-security-crypto* && "$cp_list" == *mysql-connector-j* ]] || { echo 'Check Maven dependencies.'; exit 1; }
read -rp 'Local demo database JDBC URL: ' DB_URL </dev/tty
export DB_URL
read -rp 'Local MySQL username: ' mysql_user </dev/tty
read -rsp 'Local MySQL password: ' mysql_pass </dev/tty
echo
read -rsp 'Choose a NEW demo admin password (12-72 characters): ' demo_pass </dev/tty
echo
read -rsp 'Confirm demo admin password: ' confirm_pass </dev/tty
echo
[[ "$demo_pass" == "$confirm_pass" ]] || { echo 'Passwords differ. Nothing saved.'; exit 1; }
printf '%s\n' "$mysql_user" "$mysql_pass" "$demo_pass" |
    MSYS2_ARG_CONV_EXCL='*' java -cp "$cp_list" tools/CreateDemoAdmin.java
