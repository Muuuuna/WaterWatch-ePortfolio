# Water Watch e-Portfolio — A206714 YU RUNHE

A simple GitHub Pages e-Portfolio for **TK2323 Mobile Programming**.

The page is one compact page of seven framed cards:

- **LAB1** — Static Water Watch layout with Jetpack Compose
- **LAB2** — Text input, state and a growing reading list
- **LAB3** — Material 3 cards and expandable reading cards
- **LAB4** — Navigation Compose and ViewModel
- **LAB5** — Room database
- **PROJECT1** — Water Watch: five screens, grading, analysis and report
- **PROJECT2** — Room + Firestore + GPS/weather + camera + search/filter/export

Each entry has a short English description, the app image(s), and two buttons:

- **Video** → the YouTube link taken from `E:\video`
- **Code** → the matching folder in the GitHub repository:
  `https://github.com/Muuuuna/WaterWatch-ePortfolio/tree/main/lab1` … `project2`

Each card has a soft rounded frame, a pastel illustration panel and a matching
accent colour. The page background stays warm beige.

## Files

```text
eportfolio/
  index.html       simple seven-entry portfolio page
  styles.css       simple responsive layout
  assets/          app images
  lab1/ … lab5/    copied E:\A206714_YURUNHE_LABx projects + code viewer index.html
  project1/        copied E:\A206714_YURUNHE_RIMANIZA_Project1 + code viewer index.html
  project2/        copied Project2/WaterWatch2 + code viewer index.html
  README.md
```

Each `lab*` / `project*` folder contains the full project source (build caches,
`.idea`, `.gradle`, `.kotlin`, `local.properties` and `*.iml` are excluded) plus
a generated `index.html` viewer listing its source files. The **Code** button
opens the matching folder on GitHub in a new tab. The local viewer remains
available as `lab1/index.html` … `project2/index.html`.

## Publish with GitHub Pages

1. Create a GitHub repository.
2. Upload the contents of this folder to the repository root, keeping all folders
   (`assets`, `lab1`…`lab5`, `project1`, `project2`) together.
3. Repository → **Settings → Pages** → **Deploy from a branch** → `main` / `(root)`.
4. Open the generated GitHub Pages URL.

Because the video links are absolute YouTube links and the code links are
relative paths inside the same repository, the buttons keep working after
uploading the whole folder to GitHub Pages.

## Notes

- No profile, dossier, navigation collection, tags, config file or JavaScript
  is required. The page is plain HTML + CSS.
- Videos are linked from the seven text files in `E:\video`.
- Project 2 is copied from `Project2\WaterWatch2`.
- The LAB1–LAB4 and PROJECT1 app images were rebuilt as clean previews from
  the project code; LAB5 and PROJECT2 use the real app screenshots.
