package main

import (
	amqp "github.com/rabbitmq/amqp091-go"
	"log"
)

func ConnectRabbit() (*amqp.Connection, *amqp.Channel) {

	conn, err := amqp.Dial("amqp://guest:guest@localhost:5672/")
	if err != nil {
		log.Fatal("RabbitMQ connection error:", err)
	}

	ch, err := conn.Channel()
	if err != nil {
		log.Fatal(err)
	}

	return conn, ch
}
