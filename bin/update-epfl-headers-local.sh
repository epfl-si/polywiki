#!/bin/bash

# Retrieve the latest EPFL headers

set -x

rm -rf /tmp/header.*

wget https://www.epfl.ch/templates/fragments/header.fr.html -O /tmp/header.fr.html
wget https://www.epfl.ch/templates/fragments/header.en.html -O /tmp/header.en.html

iconv -f UTF-8 -t ISO-8859-1 /tmp/header.fr.html > /tmp/header.fr.html.iso
iconv -f UTF-8 -t ISO-8859-1 /tmp/header.en.html > /tmp/header.en.html.iso

cp /tmp/header.fr.html.iso /opt/projects/polywiki/src/main/webapp/WEB-INF/jsp/template/web2010/include/header.fr.jsp
cp /tmp/header.en.html.iso /opt/projects/polywiki/src/main/webapp/WEB-INF/jsp/template/web2010/include/header.en.jsp
