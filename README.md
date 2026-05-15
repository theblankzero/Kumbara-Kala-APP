# 🏺 Kumbara Kala

> *Kumbara Kala* — Preserving the art of the potter, digitally.

A platform dedicated to celebrating, documenting, and promoting the traditional craft of Kumbara (pottery) as a living cultural art form.

---

## 📋 Table of Contents

- [About the Project](#about-the-project)
- [Features](#features)
- [Screenshots](#screenshots)
- [Tech Stack](#tech-stack)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Installation](#installation)
  - [Running the App](#running-the-app)
- [Usage](#usage)
- [Project Structure](#project-structure)
- [API Reference](#api-reference)
- [Contributing](#contributing)
- [License](#license)
- [Contact](#contact)

---

## 📖 About the Project

**Kumbara Kala** is a cultural heritage platform that brings the traditional art of Kumbara (Karnataka pottery) to the digital world. It aims to connect artisans with customers, document craft techniques for posterity, and build a community around this ancient tradition.

This project was born out of a desire to preserve and promote the living art of Kumbara pottery — one of Karnataka's most cherished craft traditions — by giving artisans a digital presence and consumers a window into authentic handmade goods.

---

## ✨ Features

- 🎨 **Artisan Profiles** — Dedicated pages for potters with their story, location, and catalog
- 🛒 **Marketplace** — Browse and purchase authentic handmade pottery
- 📸 **Gallery** — Rich visual showcase of works and the making process
- 🗺️ **Artisan Map** — Locate potters across Karnataka
- 📚 **Knowledge Base** — Tutorials, history, and techniques of Kumbara craft
- 🌐 **Multilingual** — Support for Kannada and English
- 🔔 **Notifications** — Order updates and new listing alerts
- 👤 **User Accounts** — Buyer and artisan roles with separate dashboards

---

## 📸 Screenshots

### 🏠 Home / Landing Page

<img width="719" height="1600" alt="main page" src="https://github.com/user-attachments/assets/e877915b-8b9d-4c79-9213-77aeba80b2fe" />
<img width="719" height="1600" alt="WhatsApp Image 2026-05-14 at 6 11 45 PM (1)" src="https://github.com/user-attachments/assets/f8deecdd-e6f4-41d5-aef4-d4f4bb8e9949" />
<img width="719" height="1600" alt="WhatsApp Image 2026-05-14 at 6 11 45 PM" src="https://github.com/user-attachments/assets/fdd8d154-e721-48c1-97f0-554c22e681d5" />


### 🔐 Login / Sign Up

<img width="719" height="1600" alt="login ppage" src="https://github.com/user-attachments/assets/0cc8626c-90fd-4a05-b666-555640fc6812" />

### 👤 User Dashboard
<img width="719" height="1600" alt="main page" src="https://github.com/user-attachments/assets/13b01935-915a-4780-86a5-7597f3ce0a97" />


### 🎨 Artisan Profile Page

<img width="719" height="1600" alt="user profile " src="https://github.com/user-attachments/assets/86c8a6cb-5f0f-4725-8307-1b4848b71129" />


### 🛒 Marketplace / Product Listing

<img width="719" height="1600" alt="artisan galery" src="https://github.com/user-attachments/assets/1c4d9dd1-bba7-4eba-ac19-75682b8463db" />


### 🖼️ Story card generator Page


<img width="719" height="1600" alt="story card generator" src="https://github.com/user-attachments/assets/9e1d821e-b384-4ca3-8ead-10b7720345ac" />

## Created Story cards by the User.

<img width="719" height="1600" alt="created story cards" src="https://github.com/user-attachments/assets/94e71d1d-e7a7-4713-864b-179de415a25f" />


### 📚 Knowledge Base / Blog
<img width="719" height="1600" alt="WhatsApp Image 2026-05-14 at 6 11 45 PM (2)" src="https://github.com/user-attachments/assets/05661c7a-f161-4535-a795-a486e9a5d897" />


### 📱 Mobile View

<img width="719" height="1600" alt="WhatsApp Image 2026-05-14 at 6 11 44 PM" src="https://github.com/user-attachments/assets/a5be5055-155e-4e7e-9164-5b65e3a30736" />


## 🛠️ Tech Stack

| Layer         | Technology              |
|---------------|-------------------------|
| Frontend      | React.js / Next.js      |
| Styling       | Tailwind CSS            |
| Backend       | Node.js / Express       |
| Database      | PostgreSQL / MongoDB    |
| Auth          | JWT / OAuth 2.0         |
| Storage       | AWS S3 / Cloudinary     |
| Maps          | Google Maps API         |
| Deployment    | Vercel / Railway        |

> Update this table to match your actual stack.

---

## 🚀 Getting Started

### Prerequisites

Make sure you have the following installed:

- [Node.js](https://nodejs.org/) v18 or higher
- [npm](https://www.npmjs.com/) or [yarn](https://yarnpkg.com/)
- [Git](https://git-scm.com/)
- A running instance of PostgreSQL (or MongoDB)

### Installation

1. **Clone the repository**

```bash
git clone https://github.com/your-username/kumbara-kala.git
cd kumbara-kala
```

2. **Install dependencies**

```bash
npm install
```

3. **Set up environment variables**

Copy the example environment file and fill in your values:

```bash
cp .env.example .env
```

Edit `.env` with your configuration:

```env
# App
PORT=3000
NODE_ENV=development

# Database
DATABASE_URL=your_database_connection_string

# Auth
JWT_SECRET=your_jwt_secret
GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret

# Storage
CLOUDINARY_URL=your_cloudinary_url

# Maps
GOOGLE_MAPS_API_KEY=your_maps_api_key
```

4. **Run database migrations**

```bash
npm run migrate
```

5. **Seed the database** *(optional)*

```bash
npm run seed
```

### Running the App

**Development mode:**

```bash
npm run dev
```

**Production build:**

```bash
npm run build
npm start
```

The app will be available at `http://localhost:3000`.

---

## 📖 Usage

### For Buyers

1. Sign up or log in as a **Buyer**
2. Browse the **Marketplace** to discover handcrafted pottery
3. View artisan profiles to learn their story
4. Add items to cart and complete checkout
5. Track your orders from the dashboard

### For Artisans

1. Sign up or log in as an **Artisan**
2. Complete your profile with your story, location, and craft details
3. Upload your pottery to the marketplace with photos and descriptions
4. Manage orders and communicate with buyers from your dashboard

---

## 📁 Project Structure

```
kumbara-kala/
├── public/                 # Static assets
├── src/
│   ├── components/         # Reusable UI components
│   │   ├── common/         # Buttons, Cards, Modals
│   │   ├── layout/         # Header, Footer, Sidebar
│   │   └── forms/          # Form components
│   ├── pages/              # Next.js pages / React routes
│   │   ├── index.js        # Home page
│   │   ├── marketplace/    # Product listing pages
│   │   ├── artisan/        # Artisan profile pages
│   │   ├── dashboard/      # User & artisan dashboards
│   │   └── auth/           # Login, Register
│   ├── services/           # API service functions
│   ├── store/              # State management (Redux / Zustand)
│   ├── styles/             # Global styles
│   └── utils/              # Helper functions
├── server/                 # Backend (if monorepo)
│   ├── controllers/
│   ├── models/
│   ├── routes/
│   └── middleware/
├── screenshots/            # App screenshots for README
├── .env.example
├── package.json
└── README.md
```

---

## 📡 API Reference

### Authentication

| Method | Endpoint              | Description           |
|--------|-----------------------|-----------------------|
| POST   | `/api/auth/register`  | Register a new user   |
| POST   | `/api/auth/login`     | Log in a user         |
| POST   | `/api/auth/logout`    | Log out               |
| GET    | `/api/auth/me`        | Get current user info |

### Artisans

| Method | Endpoint                  | Description              |
|--------|---------------------------|--------------------------|
| GET    | `/api/artisans`           | List all artisans        |
| GET    | `/api/artisans/:id`       | Get artisan profile      |
| PUT    | `/api/artisans/:id`       | Update artisan profile   |

### Products

| Method | Endpoint                  | Description              |
|--------|---------------------------|--------------------------|
| GET    | `/api/products`           | List all products        |
| GET    | `/api/products/:id`       | Get product details      |
| POST   | `/api/products`           | Create a new product     |
| PUT    | `/api/products/:id`       | Update a product         |
| DELETE | `/api/products/:id`       | Delete a product         |

### Orders

| Method | Endpoint                  | Description              |
|--------|---------------------------|--------------------------|
| GET    | `/api/orders`             | List user orders         |
| POST   | `/api/orders`             | Place a new order        |
| GET    | `/api/orders/:id`         | Get order details        |

---

## 🤝 Contributing

Contributions are welcome and greatly appreciated!

1. **Fork** the repository
2. Create your feature branch: `git checkout -b feature/your-feature-name`
3. Commit your changes: `git commit -m 'Add: your feature description'`
4. Push to the branch: `git push origin feature/your-feature-name`
5. Open a **Pull Request**

Please make sure to update tests as appropriate and follow the existing code style.

---

## 📜 License

This project is licensed under the **MIT License**. See the [LICENSE](./LICENSE) file for details.

---

## 📬 Contact

**Project Maintainer** — [Your Name](mailto:your@email.com)

- GitHub: [@your-username](https://github.com/your-username)
- Instagram: [@kumbarakala](https://instagram.com/kumbarakala)
- Website: [kumbarakala.in](https://kumbarakala.in)

---

> *"Clay in the hands of the Kumbara becomes not just a vessel, but a story."*

---

<p align="center">Made with ❤️ for the artisans of Karnataka</p>
