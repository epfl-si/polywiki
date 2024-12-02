FROM ruby:2.5

RUN apt-get update && apt-get install -y ruby-mysql2 && rm -rf /var/lib/apt/lists/* 

COPY ./ror  /app

WORKDIR /app

RUN bundle install
