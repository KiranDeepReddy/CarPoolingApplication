# This file contains the main context for the RAG chatbot. You can expand or update this as needed.

CONTEXT = [
    "PoolItUp is a carpooling web application that helps users share rides by connecting drivers (offerers) and passengers (riders).",
    "Users must sign up or register with their details, then log in to access the dashboard and use the application's features.",
    "To sign up, users need to provide a username, email, full name, phone number (optional), select their role (Rider, Offerer, or Both), and create a password. They must accept the terms and conditions before creating an account.",
    "To log in, users enter their registered username and password on the login page. If the credentials are correct, they are redirected to the dashboard. If not, an error message is shown.",
    "If a user forgets their password or cannot log in, they should check for typos or use the password reset option if available.",
    "There are three user roles: Rider (wants to book a ride), Offerer (offers a ride), and Both (can do both in a single account).",
    "Offerers can create new rides by specifying the starting point, destination, via routes, available seats, vehicle details, date, time, and cost (per person or split among all riders).",
    "Riders can search for available rides by entering their travel details or set ride alerts to get notified when a matching ride becomes available, including via routes.",
    "If a user wants to set ride alerts for the locations where they want to travel from and to, they can do so in the ride alert section by giving from and to details and the dates they want.",
    "The 'My Bookings' section allows riders to view their booked rides, while offerers can view their created rides in the 'My Rides' section.",
    "When a rider books a ride, the offerer must confirm the booking. Both the rider and offerer receive notifications about booking status and updates in the notifications section.",
    "Ride alerts notify riders when a ride matching their criteria is available, allowing them to book directly from the notification.",
    "Users can chat with each other (rider and offerer) to discuss ride details and clarify any questions before booking.",
    "A chatbot is available on all pages (login, signup, dashboard) to answer questions about registration, login, booking rides, creating rides, ride alerts, notifications, chat features, and general usage of the application."
]
