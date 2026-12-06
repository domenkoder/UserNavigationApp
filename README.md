# TechStore Showcase App 📱🛒

**TechStore Showcase** is an Android mobile application developed as part of the **Mobile Applications** course (Naloga 8: Uporabniška navigacija in delo z meniji / User Navigation & Menus). 

The app features a modern product catalog with concrete personalized categories (**Footwear**, **Clothing**, **Electronics**), demonstrating advanced Android UI navigation principles, CRUD operations, context & option menus, persistent JSON storage, dark theme support, and responsive layouts.

---

## 🚀 Key Features & Architectural Highlights

### 1. 🌐 Navigation Patterns
- **Descendant Navigation (Parent → Child):** Main catalog dashboard seamlessly leads to category lists and item detail screens (`DetailActivity`).
- **Ancestral Navigation (Child → Parent / Up Navigation):** Integrated Up arrow (`android:parentActivityName=".MainActivity"`) in toolbar for `DetailActivity`, `AddEditProductActivity`, and `SettingsActivity`.
- **Lateral Navigation (Sibling → Sibling):** Horizontal swipe navigation between category tabs (**Footwear**, **Clothing**, **Electronics**, **All**, **Favorites**) powered by `ViewPager2`, `FragmentStateAdapter`, and `TabLayoutMediator`.
- **Back Navigation (Back Stack):** Maintained standard Android Back Stack behavior across screens without cluttering history during tab switches.

### 2. 🎨 UI & Layout Components
- **Navigation Drawer (`DrawerLayout` & `NavigationView`):** Slide-out drawer with a header layout (`nav_header_main.xml`) featuring app logo, user details, and single-selection menu navigation (Home, Categories, Favorites, Settings, Share App, About).
- **Horizontal Carousel:** Top featured products carousel on the home screen rendered with horizontal `RecyclerView`.
- **Dynamic List View & Grid View:** Toggleable product view layout using `LinearLayoutManager` (List View) and `GridLayoutManager` (Grid View), persisted in `SharedPreferences`.
- **Floating Action Button (FAB):** Quick access button to add new products.
- **ScrollView Master/Detail Flow:** Deep product view with detailed descriptions, price badges, category tags, rating stars, and interactive action buttons.

### 3. 🛠️ CRUD & Menus
- **Create:** Add new items via FAB or toolbar action opening `AddEditProductActivity` (includes field validation for Title, Category Spinner, Price, Short & Long Descriptions, and Favorite toggle).
- **Read:** Search (`SearchView` in toolbar), category filtering, favorite filtering, and sorting (Title A-Z / Z-A, Price Low-High / High-Low, Rating).
- **Update:** Edit existing products with pre-filled inputs.
- **Delete:** Remove products with an `AlertDialog` confirmation dialog and instant UI list refresh.
- **Context Menu:** Long-pressing any product item triggers a contextual menu (**Edit**, **Favorite**, **Share**, **Copy to Clipboard**, **Delete**).
- **Options Menu:** Toolbar actions for Search, Add, List/Grid View Toggle, Sort Options, Favorites Filter, Settings, and About dialog.
- **Implicit Intent Sharing:** Share product info or app details via `Intent.ACTION_SEND`.
- **Clipboard Management:** Copy item details to system clipboard using `ClipboardManager`.

### 4. 💾 Persistent Storage & Customization
- **JSON Local Storage:** Product catalog is persisted in internal storage (`products_catalog.json`) with auto-seeding of 15 initial items across 3 categories.
- **SharedPreferences & Dark Theme:** Theme preference (Light / Dark Mode via `AppCompatDelegate`), default view mode (List / Grid), and font size settings persisted across sessions.
- **Custom Launcher Icon:** Custom vector adaptive launcher icon (`ic_launcher` & `ic_launcher_round`).

---

## 📸 Application Screenshots

| Main Dashboard & Carousel | Navigation Drawer | List & Grid Modes |
| :---: | :---: | :---: |
| *(Main screen with Featured Carousel & Category Tabs)* | *(Slide-out Navigation Drawer)* | *(List & Grid View modes)* |

| Product Detail Screen | Add / Edit Product Form | Settings Screen |
| :---: | :---: | :---: |
| *(ScrollView detail layout)* | *(Input form with validation)* | *(Dark Mode & Preferences)* |

---

## 🛠️ How to Build and Run

1. **Clone Repository:**
   ```bash
   git clone https://github.com/domenkoder/UserNavigationApp.git
   cd UserNavigationApp
   ```
2. **Open in Android Studio:**
   - Open Android Studio, select **Open**, and pick the project root folder.
3. **Build APK:**
   - In terminal or Android Studio Gradle panel, run:
     ```bash
     ./gradlew assembleDebug
     ```
   - Generated APK location: `app/build/outputs/apk/debug/app-debug.apk`.
4. **Install on Android Device / Emulator:**
   - Run directly from Android Studio onto a connected Android phone or emulator.

---

## 📝 Project Details
- **Student / Author:** Domen Koder
- **Course:** Mobile Applications (Mobilne aplikacije)
- **Module:** Naloga 8 - Uporabniška navigacija in delo z meniji
- **Language:** Java / Android SDK (Min SDK 29, Target SDK 37)
- **UI Framework:** Material 3 / AppCompat / AndroidX
