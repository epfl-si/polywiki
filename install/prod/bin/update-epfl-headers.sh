#!/bin/bash

# Update the EPFL headers

HEADER_FR=/srv/tomcat/wiki/webapps/ROOT/WEB-INF/jsp/template/web2010/include/header.fr.jsp
HEADER_EN=/srv/tomcat/wiki/webapps/ROOT/WEB-INF/jsp/template/web2010/include/header.en.jsp

set -x

rm -rf /tmp/header.*

wget https://www.epfl.ch/templates/fragments/header.fr.html -O /tmp/header.fr.html
wget https://www.epfl.ch/templates/fragments/header.en.html -O /tmp/header.en.html

iconv -f UTF-8 -t ISO-8859-1 /tmp/header.fr.html > /tmp/header.fr.html.iso
iconv -f UTF-8 -t ISO-8859-1 /tmp/header.en.html > /tmp/header.en.html.iso

chmod +w $HEADER_FR
chmod +w $HEADER_EN

cp /tmp/header.fr.html.iso $HEADER_FR
cp /tmp/header.en.html.iso $HEADER_EN

chmod -w $HEADER_FR
chmod -w $HEADER_EN
