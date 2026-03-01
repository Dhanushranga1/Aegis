# =============================================================================
# Aegis Frontend — Multi-stage Docker build
# Stage 1: Install dependencies and build the Next.js app
# Stage 2: Serve the production build on a minimal Node image
# =============================================================================

# Stage 1: Build
FROM node:20-alpine AS builder

WORKDIR /app
COPY package.json package-lock.json* ./
RUN npm ci --quiet

COPY . .
RUN npm run build

# Stage 2: Runtime
FROM node:20-alpine AS runner

RUN addgroup -S aegis && adduser -S aegis -G aegis
USER aegis

WORKDIR /app
ENV NODE_ENV=production

COPY --from=builder /app/public ./public
COPY --from=builder /app/.next/standalone ./
COPY --from=builder /app/.next/static ./.next/static

EXPOSE 3000

ENV PORT=3000
ENV HOSTNAME="0.0.0.0"

CMD ["node", "server.js"]
