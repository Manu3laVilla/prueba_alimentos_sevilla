FROM node:24-alpine
WORKDIR /app
RUN printf '%s\n' '{"type":"module"}' > package.json
COPY server.js ./
USER node
EXPOSE 4000
CMD ["node", "server.js"]