# Google Cloud Run optimized Dockerfile for UrbanSetu Backend
FROM python:3.12-slim

# Set environment variables for production execution
ENV PYTHONUNBUFFERED=1
ENV PYTHONDONTWRITEBYTECODE=1
ENV PORT=8080

WORKDIR /app

# Install minimal system tools (curl for healthchecks)
RUN apt-get update && apt-get install -y --no-install-recommends \
    curl \
    && rm -rf /var/lib/apt/lists/*

# Copy and install python dependencies
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

# Copy application code
COPY . .

# Expose Cloud Run default port
EXPOSE 8080

# Production startup command using Gunicorn WSGI server
CMD exec gunicorn --bind :$PORT --workers 1 --threads 8 --timeout 120 app:app
