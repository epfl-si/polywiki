FROM httpd:2.4
# RUN apt-get update && apt-get install -y curl iputils-ping
RUN echo "Include conf/extra/app.conf" >> /usr/local/apache2/conf/httpd.conf
COPY ./docker/proxy/app.conf /usr/local/apache2/conf/extra/app.conf