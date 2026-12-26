# Build stage
FROM node:22-alpine AS builder

WORKDIR /app

COPY package*.json ./

RUN npm ci

COPY . .

RUN npm run build -- --configuration production

# Serve stage
FROM nginx:stable-alpine

# The production build uses outputPath "dist/marketplace-frontend/browser" and the
# @angular/build:application (esbuild) builder nests the browser output one level
# deeper than the base output dir, so index.html actually lands at
# dist/marketplace-frontend/browser/browser/index.html (verified against a real
# build artifact). Copy that inner folder to the nginx web root.
COPY --from=builder /app/dist/marketplace-frontend/browser/browser /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

HEALTHCHECK --interval=30s --timeout=10s --start-period=30s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:80/health || exit 1

CMD ["nginx", "-g", "daemon off;"]