# Fintrix - Smart Daily Expense Tracker - Android Developer Assignment

## App Overview
This is a feature-complete expense tracking application designed for small business owners. It helps users track daily expenses across categories (Food, Travel, Staff, Utility), view spending patterns, and generate reports. Built with Jetpack Compose using clean MVVM architecture with Room database for local persistence.

## Key Features Implemented
 **Expense Entry Screen**
- Title, amount, category selection, optional notes
- Real-time "Total Spent Today" calculation
- Success animation on submission

 **Expense List Screen**
- View expenses by day/week/month/custom date
- Filter by category
- Delete expenses with confirmation

 **Expense Report Screen**
- 7-day spending visualization
- Category-wise breakdown
- Export/share functionality

 **Technical Features**
- Jetpack Compose UI
- MVVM architecture with StateFlow
- Room Database with TypeConverters
- Light/Dark theme toggle
- Animated transitions

## AI Usage Summary
I leveraged AI tools in the following ways:

1. **Architecture Guidance**
   - Used ChatGPT to validate MVVM structure decisions
   - Generated initial Room database setup templates

2. **Code Optimization**
   - Improved Compose UI performance with AI suggestions
   - Refactored ViewModel logic for better state management

3. **Problem Solving**
   - Resolved date handling issues in Room queries
   - Fixed animation synchronization problems

4. **Documentation**
   - Generated code comments for complex functions
   - Structured this README with AI assistance

## Prompt Logs
Here are key prompts I used during development:

1. *"How to implement a type-safe navigation system in Jetpack Compose with MVVM?"*
   - Used to design the navigation graph

2. *"Best way to animate a success state after form submission in Compose?"*
   - Implemented the checkmark animation

3. *"Show me a clean way to handle date filtering in Room database"*
   - Resulted in the date query implementations

4. *"How to create a responsive expense chart in Jetpack Compose?"*
   - Led to the MPAndroidChart integration

## APK Download
[Download APK Here](#) *(https://drive.google.com/file/d/1dgL-C5nLQGNqJMiS-D1axNJtRTPF3vjB/view?usp=sharing)*

## Screenshots

### Expense Entry
| Light Mode | Dark Mode |
|------------|-----------|
| ![Expense Entry (Light)](screenshots/expense_screen_light.jpeg) | ![Expense Entry (Dark)](screenshots/expense_screen_dark.jpeg) |

### Expense List
| Regular View | Empty State |
|--------------|-------------|
| ![Expense List](screenshots/expense_list_screen.jpeg) | ![Empty List](screenshots/expense_emptylist_screen.jpeg) |

### Reports
| Empty Report | Data View | Full Report |
|--------------|-----------|-------------|
| ![Empty Report](screenshots/expense_report_emptyscreen.jpeg) | ![Report with Data](screenshots/expense_report_screen.jpeg) | ![Final Report](screenshots/expense_report_finalscreen.jpeg) |


## Technical Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose
- **Architecture**: MVVM
- **Database**: Room with Flow
- **Charts**: MPAndroidChart
- **Permissions**: Accompanist
- **DI**: Manual Dependency Injection

## How to Build
1. Clone the repository
2. Open in Android Studio Flamingo or later
3. Sync Gradle dependencies
4. Run on emulator or device (API 26+)
