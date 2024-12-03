FROM httpd:2.4
# RUN apt-get update && apt-get install -y curl iputils-ping
RUN mkdir -p /usr/local/apache2/conf/app && echo "Include conf/app/modules.conf" >> /usr/local/apache2/conf/httpd.conf && echo "Include conf/app/app.conf" >> /usr/local/apache2/conf/httpd.conf
RUN sed -i 's/^Listen 80/# Listen 80/' /usr/local/apache2/conf/httpd.conf
COPY ./docker/proxy/modules.conf /usr/local/apache2/conf/app/modules.conf
COPY ./docker/proxy/app.conf /usr/local/apache2/conf/app/app.conf
