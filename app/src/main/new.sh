sh
# ایک خالی فائل بنائیں جس کا نام .nojekyll ہو
echo "" > .nojekyll

# اسے گٹ میں شامل کریں اور پش کریں
git add .nojekyll
git commit -m "Disable Jekyll for GitHub Pages"
git push