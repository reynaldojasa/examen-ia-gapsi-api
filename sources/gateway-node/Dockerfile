FROM node:20-alpine
WORKDIR /app

COPY package*.json ./
RUN npm ci --omit=dev

COPY src ./src

# Cloud Run inyecta $PORT; config.js ya lo lee de process.env.PORT
ENV NODE_ENV=production
EXPOSE 3000
CMD ["node", "src/server.js"]
