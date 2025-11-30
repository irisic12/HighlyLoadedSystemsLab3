
.PHONY: build up down logs clean test

build:
	@echo "Building Java app using Docker..."
	docker run --rm -v "$(PWD)":/app -w /app maven:3.8.6-openjdk-11 mvn clean package
	@echo "Building Docker images..."
	docker compose build

up:
	@echo "Starting services..."
	docker compose up -d
	@echo "RabbitMQ UI: http://localhost:15672 (guest/guest)"

down:
	@echo "Stopping services..."
	docker compose down

logs:
	@echo "Showing logs..."
	docker compose logs -f

clean:
	@echo "Cleaning up..."
	docker compose down -v
	docker system prune -f

test:
	@echo "Testing system..."
	@echo "Producer logs:"
	docker compose logs producer --tail=5
	@echo "Workers logs:"
	docker compose logs worker1 worker2 worker3 --tail=3

status:
	@echo "Container status:"
	docker compose ps

demo:
	@echo "Starting demo..."
	make build
	make up
	@sleep 10
	@echo "System started! Check: http://localhost:15672"
	@echo "Run 'make logs' to see real-time activity"
