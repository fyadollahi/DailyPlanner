

\# Daily Planner



Daily Planner is a native Android application developed

as a university project for the Mobile Application

Development course.



The application allows users to create, organize,

manage, and track their daily activities.



\## Features



\- Create new activities

\- Enter activity titles and descriptions

\- Select activity dates and times

\- Display saved activities using RecyclerView

\- View activity details

\- Edit existing activities

\- Delete activities with a confirmation dialog

\- Mark activities as completed or pending

\- Display total and completed activity counts

\- Store activities locally using SQLite

\- Preserve data after restarting the application

\- Custom application launcher icon



\## Technologies



| Technology | Purpose |

|------------|---------|

| Java | Application programming |

| XML | User interface design |

| Android Studio | Development environment |

| SQLite | Local database |

| RecyclerView | Activity list |

| Gradle | Build management |

| Git and GitHub | Version control |



\## Application Architecture



The application consists of the following main classes:



\- MainActivity.java

\- AddEditTaskActivity.java

\- TaskDetailsActivity.java

\- Task.java

\- TaskAdapter.java

\- DatabaseHelper.java



\## Database Structure



Database name: daily\_planner.db



Table name: tasks



| Column | Data Type |

|--------|-----------|

| id | INTEGER |

| title | TEXT |

| description | TEXT |

| task\_date | TEXT |

| task\_time | TEXT |

| is\_completed | INTEGER |



\## CRUD Operations



\- Create: Add new activities

\- Read: Display saved activities and details

\- Update: Edit activities and completion status

\- Delete: Remove activities



\## How to Run



1\. Clone or download the repository.

2\. Open the project in Android Studio.

3\. Allow Gradle synchronization to complete.

4\. Configure an Android emulator or physical device.

5\. Select the app configuration.

6\. Click Run.



\## Version Control



The project was developed incrementally using Git.



Major development milestones include:



1\. Initial Android Studio project

2\. XML interface design

3\. Activity form and navigation

4\. SQLite database implementation

5\. RecyclerView integration

6\. Activity details and management

7\. Activity editing

8\. User interface enhancement

9\. Custom launcher icon



\## Project Information



Course: Mobile Application Development



Platform: Android



Programming Language: Java



Project Type: University Project



\## Developer



Developed by fyadollahi.



