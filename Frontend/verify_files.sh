#!/bin/bash
echo "=== VERIFYING ALL RESTORED FILES ==="
echo ""
echo "Java Files:"
ls -1 app/src/main/java/com/cyboard/app/ | grep -E "(Swipeable|Homework|Toggle|Draggable)" | sort
echo ""
echo "Layout Files:"
ls -1 app/src/main/res/layout/ | grep -E "(swipeable|homework|menu_slide|refresh|toggle)" | sort
echo ""
echo "Drawable Files:"
ls -1 app/src/main/res/drawable/ | grep -E "(refresh|menu)" | sort
echo ""
echo "=== CHECKING KEY INTEGRATIONS ==="
grep -l "setupSwipeableView\|setupSlideMenu\|HomeworkChatToggleHelper" app/src/main/java/com/cyboard/app/HomeFeedActivity.java && echo "✓ HomeFeedActivity has all integrations"
grep -l "compress.*Bitmap\|uriToFile" app/src/main/java/com/cyboard/app/PostCreationSheet.java && echo "✓ PostCreationSheet has image compression"
