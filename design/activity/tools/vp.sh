#!/bin/sh
# Chạy một lệnh dòng lệnh của Visual Paradigm (com.vp.cmd.<Lệnh>), vd:
#   design/activity/tools/vp.sh ImportXML -project <file.vpp> -file <file.xml>
#   design/activity/tools/vp.sh ExportDiagramImage -project <file.vpp> -out <thư mục> -diagram "*" -type png
# Các script trong "Visual Paradigm.app/Contents/Resources/app/scripts" dùng tuỳ chọn JVM cũ
# -XX:MaxPermSize nên không chạy được với JRE đi kèm; file này gọi cùng lớp Java nhưng bỏ tuỳ chọn đó.
# Đường dẫn tham số phải là đường dẫn tuyệt đối (lệnh chạy trong thư mục bin của VP).
CLS="$1"; shift
APP="${VP_HOME:-/Applications/Visual Paradigm.app/Contents/Resources/app}"
cd "$APP/bin" || exit 1
JAVA="../../jre.bundle/Contents/Home/jre/bin/java"
[ -f "$JAVA" ] || JAVA="../../jre.bundle/Contents/Home/bin/java"
[ -f "$JAVA" ] || JAVA=java
CP=".:../lib/vpplatform.jar:../lib/jniwrap.jar:../lib/winpack.jar:../ormlib/orm.jar:../ormlib/orm-core.jar"
for i in 01 02 03 04 05 06 07 08 09 10 11 12 13 14 15 16 17 18 19 20; do CP="$CP:../lib/lib$i.jar"; done
exec "$JAVA" -Xms256m -Xmx1024m -Djava.awt.headless=${HEADLESS:-true} -cp "$CP" "com.vp.cmd.$CLS" "$@"
