FROM node:22-alpine
WORKDIR /app

COPY package*.json ./
RUN npm install --omit=dev

COPY . .

ENV PORT=3000
ENV BACKEND_URL=http://backend:8081
ENV API_BASE=http://localhost:8081

EXPOSE 3000
CMD ["npm", "start"]
