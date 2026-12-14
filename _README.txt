TopFive v2 update
================

This zip contains only the files changed in this update. Extract it
OVER your existing C:\TopFive project (paths are relative to C:\TopFive).

WHAT'S NEW
  1. Drag-to-reorder: the broken up/down arrows are gone. Each pending
     task has a drag handle (six-dot icon) on the right. Long-press it
     to drag the row up/down; drop to save the new order.
  2. Add task FROM the notification: the pinned notification now has an
     "Add task" action. Tap it, type the title, hit send. The task is
     added at the end of your pending list without opening the app.
  3. Completed section: completed tasks move to a dedicated COMPLETED
     section below the pending list, with the completion timestamp
     shown. You delete them yourself (Undo to bring one back, or the
     trash icon to remove one, or "Remove all" to clear the section).
  4. Notification checkbox behaviour: ticking a checkbox in the
     notification moves that task to the Completed section and the next
     pending task automatically fills its slot.
  5. UI polish: Material 3 cards, indigo primary, drag handle, badge
     priority numbers, strikethrough completed titles, subtitle hint
     in the toolbar.

INSTALL
  1. Close Android Studio if open.
  2. Extract this zip over C:\TopFive (overwrite all). On Windows:
        cd C:\TopFive
        powershell -Command "Expand-Archive -Path C:\Path\To\TopFive_v2.zip -DestinationPath C:\TopFive -Force"
  3. Delete the obsolete file (the zip won't remove files):
        del C:\TopFive\app\src\main\java\com\topfive\app\ui\TaskAdapter.kt
  4. Rebuild:
        cd C:\TopFive
        gradlew.bat assembleRelease --no-daemon
  5. Install app\build\outputs\apk\release\app-release.apk on your phone.

GIT (push to your repo after extracting):
  cd C:\TopFive
  git add -A
  git commit -m "feat: drag-to-reorder, add task from notification, completed section, UI polish"
  git push origin main
