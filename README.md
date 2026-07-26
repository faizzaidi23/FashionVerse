# Open Fashion (FashionVerse)

A native Android e-commerce app for fashion shopping, built entirely with **Kotlin** and **Jetpack Compose**. It supports both buyer and seller roles from a single codebase — buyers browse, wishlist, and order products, while a designated seller account manages the product catalog and order fulfillment.

## Features

**Buyer**
- Email/password authentication with Firebase Auth
- Browse products in a responsive grid with pull-to-refresh
- Live search by product name or brand
- Product detail screen with image carousel, size & color selection, and expandable description/material/care sections
- Wishlist with instant optimistic UI updates
- Cart with quantity controls and real-time total calculation
- Checkout flow that validates profile completeness (name, phone, address) before placing an order
- Order history with expandable item lists and live status tracking (Pending → Approved → Shipped → Delivered)
- In-app notifications for order status changes with unread badge count
- Editable profile (name, phone, address)

**Seller**
- Seller Dashboard to add, edit, and delete products
- Multi-select pickers for sizes, colors, and categories
- Product image upload from camera or gallery via Cloudinary
- Seller Orders screen to view buyer details and advance order status
- Automatic buyer notification on every status change

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose (100% Compose, no XML layouts), Material 3
- **Architecture:** MVVM with Repository pattern
- **Backend:** Firebase Authentication, Cloud Firestore
- **Image Handling:** Coil (loading), Cloudinary (upload/hosting)
- **Async:** Kotlin Coroutines & Flow
- **Navigation:** Jetpack Navigation Compose

## Screenshots

<table>
  <tr>
    <td align="center"><img src="screenshots/login.png" width="260"/><br/><b>Login</b><br/>Sign in with email/password or Google</td>
    <td align="center"><img src="screenshots/onboarding.png" width="260"/><br/><b>Onboarding</b><br/>Welcome banner leading into the shop</td>
  </tr>
  <tr>
    <td align="center"><img src="screenshots/home.png" width="260"/><br/><b>Home</b><br/>Browse products in a two-column grid with wishlist toggle</td>
    <td align="center"><img src="screenshots/search.png" width="260"/><br/><b>Search</b><br/>Live filtering by product name or brand</td>
  </tr>
  <tr>
    <td align="center"><img src="screenshots/product_showcase.png" width="260"/><br/><b>Product Detail</b><br/>Image carousel with price and stock status</td>
    <td align="center"><img src="screenshots/product_selection.png" width="260"/><br/><b>Size & Color Selection</b><br/>Pick a size and color before adding to cart</td>
  </tr>
  <tr>
    <td align="center"><img src="screenshots/cart.png" width="260"/><br/><b>Cart</b><br/>Adjust quantities and view the running total</td>
    <td align="center"><img src="screenshots/orders.png" width="260"/><br/><b>My Orders</b><br/>Track order status from Pending to Delivered</td>
  </tr>
  <tr>
    <td align="center"><img src="screenshots/profile.png" width="260"/><br/><b>Edit Profile</b><br/>Update name, phone, and delivery address</td>
    <td align="center"><img src="screenshots/profile_menu.png" width="260"/><br/><b>Profile Menu</b><br/>Quick access to orders, wishlist, notifications, and seller tools</td>
  </tr>
</table>

## Getting Started

1. Clone the repo
```bash
   git clone https://github.com/faizzaidi23/<repo-name>.git
```
2. Open the project in Android Studio
3. Add your own `google-services.json` file to the `app/` directory (get it from the Firebase Console)
4. Update the Cloudinary `upload_preset` and cloud name in `SellerRepository.kt` with your own credentials
5. Build and run on an emulator or physical device (min SDK: check `build.gradle`)

## Project Structure

\`\`\`
com.example.fashionverse/
├── authentication/     # Login, register, auth state
├── Cart/                # Cart data, repository, viewmodel, UI
├── Order/               # Order placement and history
├── WishList/            # Wishlist data and UI
├── notifications/       # In-app order status notifications
├── profile/             # User profile management
├── sellerPart/           # Seller dashboard, product CRUD, order management
├── screens/              # Top-level screen composables
├── Sections/             # Reusable UI sections (header, bottom bar, banners)
├── productDetailScreenSections/  # Product detail sub-components
├── Navigation/           # Nav graph and bottom nav items
└── ui/theme/             # Colors, typography, theme
\`\`\`

## License

This project was built for learning and portfolio purposes.