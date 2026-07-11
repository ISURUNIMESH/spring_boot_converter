FROM node:22-alpine
WORKDIR /app

COPY package*.json ./
RUN npm ci

COPY . .

ENV BACKEND_URL=http://backend:8082
EXPOSE 3001

CMD ["npm", "start"]
