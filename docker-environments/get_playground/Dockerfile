FROM python:3.9-slim

WORKDIR /app

# Install Flask
RUN pip install flask

# Create the app file
COPY app.py .

# Create a simple HTML template
RUN mkdir templates
COPY templates/index.html templates/

EXPOSE 5001

CMD ["python", "app.py"]