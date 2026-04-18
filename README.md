FitFlix — Movies On. Calories Gone.

FitFlix is an Advanced Computer Programming project developed by Group Jinmas.
It is a Java-based Object-Oriented Programming (OOP) application that combines entertainment and fitness by allowing users to watch movies while exercising at the same time.

Project Overview: Many people delay or avoid exercise because they prefer relaxing activities like watching movies. FitFlix solves this problem by merging both experiences into one. Instead of choosing between entertainment and fitness, users can enjoy movies while staying active, making workouts more engaging and enjoyable.

Key Features
🎥 Browse and select movies and workout videos
🏋️ Customize workouts with features like: Calorie counter, Workout timer
🎬 Enhance movies with: Subtitles, HD quality
📋 Add content to a personalized queue
▶️ Start a session that tracks: Time spent, Calories burned, Progress completion
📊 View a summary report after each session
🔔 Real-time notifications via observer system (coach, tracker, display)

OOP Concepts Applied:
Encapsulation – Private data with controlled access through methods
Abstraction – Interfaces and abstract classes for flexible design
Inheritance – Shared structure across content and decorators
Polymorphism – Unified handling of content and observers

Design Patterns Used:
Factory Pattern – Centralized creation of workout and movie objects
Decorator Pattern – Dynamic addition of optional features
Observer Pattern – Real-time updates during active sessions

System Structure - The project is organized into modular components:
FitFlixApp – Main application and UI (Java Swing)
Content – Interface for all content types
WorkoutVideo & MovieContent – Core content classes
ContentFactory – Object creation handler
ContentDecorator + subclasses – Feature customization
Session – Manages queue, tracking, and session flow
SessionObserver + observers – Handles live updates

Goal: FitFlix aims to promote a healthier lifestyle by making exercise more enjoyable and less of a chore, encouraging users to stay active while doing something they love.

Members:
6838033021 Jasmin langhein
6838035321 Jitpinan Pho-Oncharoon
6838071921 Chutirada Santivorapong
