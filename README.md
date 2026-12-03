# INKSPACE – Blog Platform with Comments

INKSPACE is a full-stack blogging platform that allows users to create, publish, edit, and manage blog posts while interacting with other users through a comment system.

The platform provides user authentication, blog management, category filtering, and an administrative dashboard, offering a complete content management experience.

## Features

### User Authentication
- User registration and login.
- Secure password hashing.
- Session-based authentication.
- Role-based access control.

### Blog Management
- Create and publish blog posts.
- Edit and delete existing posts.
- View all published articles.
- Upload blog cover images.
- Organize posts by categories.

### Comment System
- Add comments to blog posts.
- Edit and delete personal comments.
- View comments under individual posts.
- Admin comment moderation.

### Search and Categories
- Search blogs by title and content.
- Filter posts by category.
- Browse recent posts.

### Admin Dashboard
- Manage registered users.
- Manage blog posts.
- Moderate comments.
- View website statistics.

## Technology Stack

| Technology | Purpose |
|---|---|
| HTML5 | Website structure |
| CSS3 | Styling and layouts |
| JavaScript | Interactive functionality |
| PHP | Backend development |
| MySQL | Database management |
| PDO | Database connectivity |
| XAMPP | Local development server |
| Git & GitHub | Version control |

## Database Structure

The project uses a MySQL database named `blog_platform`.

Main database tables:
- `users` – Stores user information and authentication details.
- `posts` – Stores blog articles and related information.
- `comments` – Stores comments associated with blog posts.
- `categories` – Stores blog categories.
- `likes` – Stores post likes.

## Installation and Setup

1. Clone the repository:

   ```bash
   git clone <your-repository-link>
   ```

2. Move the project folder into the XAMPP `htdocs` directory.

3. Start Apache and MySQL using the XAMPP Control Panel.

4. Open phpMyAdmin:

   ```text
   http://localhost/phpmyadmin
   ```

5. Create a database named `blog_platform`.

6. Import the provided `database.sql` file.

7. Configure the database connection in the project's configuration file.

8. Open the application in your browser:

   ```text
   http://localhost/INKSPACE
   ```

## Security Features

- Password hashing and verification.
- PDO prepared statements.
- Input validation and sanitization.
- Protection against SQL injection.
- XSS prevention.
- Session-based authentication.
- Role-based authorization.

## Project Objective

The objective of INKSPACE is to develop practical full-stack web development skills by implementing authentication, database integration, CRUD operations, RESTful-style backend functionality, and user interaction through a commenting system.

## Future Enhancements

- Post bookmarking.
- Rich text editor.
- User notifications.
- Social sharing.
- Pagination.
- User profile customization.

## Author

Developed as a Full-Stack Web Development Project.

---

**INKSPACE – Where Ideas Find Their Voice.**
