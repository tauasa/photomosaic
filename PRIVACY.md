# Application Privacy Policy

**Photomosaic** · Effective December 12, 2026

Photomosaic is a free, open-source app by Tauasa Timoteo ("I", "me") that builds a picture out of your photos. It comes in two versions, and this policy covers both:

- **The desktop app**, which runs on your computer. Its code is at [github.com/tauasa/photomosaic](https://github.com/tauasa/photomosaic).
- **The web app**, which runs in your web browser and can be installed from it. Its code is at [github.com/tauasa/photomosaic-pwa](https://github.com/tauasa/photomosaic-pwa).

Both build the mosaic on your own device. **Neither app sends me your photos, your Google account details or any other information.** There is no Photomosaic server that receives data, and neither app has analytics, advertising or tracking.

This policy covers the apps as published at those addresses. Anyone can change and share the code, and a changed version can behave differently.

## What the desktop app uses, and where it goes

| What | How the app uses it | Where it's kept |
|---|---|---|
| Your target image and photos from a folder you choose | Reads them to build the mosaic | In memory, until you close the app |
| Photos you pick from Google Photos | Downloads a small copy of each, up to 256 × 256 pixels, to use in mosaics | In your database, until you delete it |
| The file name and type of each of those photos, the collection name you type, and the date saved | Lists your saved photos so you can use them again | In your database, with the photo |
| Your Google sign-in token | Connects to Google Photos without asking you to sign in each time | In `.photomosaic/tokens` in your home folder, until you delete it |
| Your Google and database setup files, or your database settings | Connects to the services you set up | In `.photomosaic` in your home folder, or your environment variables |
| Mosaics you save | Writes the finished image | Wherever you choose to save it |

## What the web app uses, and where it goes

The web app saves nothing about you between visits. Your photos are opened inside the browser and never leave your device, except as described under *Who else handles your data*.

| What | How the app uses it | Where it's kept |
|---|---|---|
| Your target image and the photos or folder you choose | Reads them to build the mosaic | In the page's memory, until you close or reload it |
| Photos you pick from Google Photos, with their file names | Downloads a small copy of each, up to 256 × 256 pixels, to use in mosaics | In the page's memory, until you close or reload it |
| Your Google sign-in token | Connects to Google Photos while the page is open | In the page's memory, until you close or reload it, or Google expires it after about an hour |
| The app's own files: its code, icons and fonts | Lets the app open and work offline | In your browser's storage for this site, until you clear it. None of your photos are kept there |
| Mosaics you download | Saves the finished image as a PNG | Wherever your browser saves downloads |

## Google Photos

Using Google Photos is optional in both apps. If you do:

- You sign in on Google's page, in your browser. Neither app sees your Google password.
- The app asks for one permission: to read the photos you pick in Google's photo picker (`photospicker.mediaitems.readonly`). It can't see the rest of your library, and it can't change or delete anything in it.
- Google gives the app a temporary link, ID, file name and type for each item you pick. The app downloads the photos and skips any videos. When it finishes, it asks Google to delete the picking session.
- The desktop app saves each photo to your database as Google sends it, including any details Google leaves inside the file. The web app keeps the photos only in the page's memory and saves nothing.

Photomosaic's use and transfer of information received from Google APIs adheres to the [Google API Services User Data Policy](https://developers.google.com/terms/api-services-user-data-policy), including the Limited Use requirements. Specifically, the apps use your Google Photos data only to build and save mosaics for you. It isn't sold, used for advertising, used to train AI models or read by me or anyone working for me.

## Who else handles your data

- **Google**, when you use Google Photos. Google sees your sign-in and the app's requests, and handles them under the [Google Privacy Policy](https://policies.google.com/privacy).
- **Google, for the web app's fonts and sign-in script.** Each time it opens, the web app loads its fonts from Google Fonts and, when Google Photos is set up, Google's sign-in script. Your browser asks Google for these directly, so Google receives your IP address and browser details, even if you never use Google Photos.
- **The website the web app is served from.** Like any website, the server that delivers the app's files receives your IP address and browser details with each request, and may keep them in its logs. The app never sends it your photos.
- **Your database provider**, if you connect the desktop app to a Postgres database someone else runs. Your photos are sent there, and whoever runs it may be able to see them.
- **GitHub**, when you visit the project's pages or report an issue, under the [GitHub Privacy Statement](https://docs.github.com/site-policy/privacy-policies/github-privacy-statement).

Neither app sends your data anywhere else.

## Keeping it safe

Both apps connect to Google over an encrypted connection. The desktop app doesn't encrypt the photos in your database or the files in `.photomosaic`, so anyone who can open them can read them. The security of your computer and your database, including whether the database connection is encrypted, depends on how you set them up.

## Deleting your data

I don't hold any of your data, so you can delete all of it yourself.

In the desktop app:

- **Photos in memory:** close the app. **Edit → Clear Tiles** removes the tile photos sooner.
- **Saved Google photos:** click **Add tiles from Saved (Postgres)**, choose a collection and click **Delete…**. To remove every saved photo at once, run `DELETE FROM tile_photo;` in your database. Any database backups keep their own copies.
- **Google sign-in:** delete the `.photomosaic/tokens` folder in your home folder, then remove the app's access in your [Google Account connections](https://myaccount.google.com/connections).
- **Saved mosaics:** delete the image files.

Deleting the app doesn't delete your saved photos, sign-in or mosaics. Removing the app's access at Google doesn't delete photos it already saved.

In the web app:

- **Photos and sign-in:** close or reload the page. To stop the web app reaching Google Photos at all, remove its access in your [Google Account connections](https://myaccount.google.com/connections).
- **The app's own files:** uninstall the app, or clear this site's data in your browser's settings.
- **Downloaded mosaics:** delete the image files.

## Changes to this policy

If either app starts handling data differently, I'll update this page and the date at the top. Earlier versions stay in the project's [public history](https://github.com/tauasa/photomosaic/commits/main/PRIVACY.md).

## Questions

[Open an issue on GitHub](https://github.com/tauasa/photomosaic/issues). Issues are public, so don't include photos, passwords or other private details.
