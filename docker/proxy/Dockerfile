FROM httpd:2.4
COPY ./app.conf /usr/local/apache2/conf/extra/app.conf
RUN echo "Include conf/extra/app.conf" >> /usr/local/apache2/conf/httpd.conf

RUN apt-get update && apt-get install -y curl iputils-ping
