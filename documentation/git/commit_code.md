# Git Workflow for Contributors

## Before Writing New Code

1. Fetch and merge the latest changes from **main** whie in your own branch:

   ```bash
   git pull origin main
   ```

   ```bash
   git fetch origin
   git merge origin/main
   ```

2. Resolve any conflicts, then continue working on your feature branch.

## After Finishing Your Work

1. Push your feature branch to the remote:
   ```bash
   git push origin <your-feature-branch>
   ```
2. On GitHub, open a Pull Request (compare & pull request) from your branch into **main**.
3. Request reviews, address feedback, then approve and merge the PR.
4. (Optional) Delete your feature branch once the PR is merged.

---

Always start by syncing with the latest `main` to avoid conflicts, and use Pull Requests to safely merge your changes.
