# Application Privacy Policy

**Photomosaic** · Effective December 11, 2026

Photomosaic is a free, open-source desktop app by Tauasa Timoteo ("I", "me"). It runs on your computer and builds a picture out of your photos.

**I don't receive your photos, your Google account details or any other information from the app.** There is no Photomosaic server, and the app has no analytics, advertising or tracking.

This policy covers the app as published at [github.com/tauasa/photomosaic](https://github.com/tauasa/photomosaic). Anyone can change and share the code, and a changed version can behave differently.

## What the app uses, and where it goes

| What | How the app uses it | Where it's kept |
|---|---|---|
| Your target image and photos from a folder you choose | Reads them to build the mosaic | In memory, until you close the app |
| Photos you pick from Google Photos | Downloads a small copy of each, up to 256 × 256 pixels, to use in mosaics | In your database, until you delete it |
| The file name and type of each of those photos, the collection name you type, and the date saved | Lists your saved photos so you can use them again | In your database, with the photo |
| Your Google sign-in token | Connects to Google Photos without asking you to sign in each time | In `.photomosaic/tokens` in your home folder, until you delete it |
| Your Google and database setup files, or your database settings | Connects to the services you set up | In `.photomosaic` in your home folder, or your environment variables |
| Mosaics you save | Writes the finished image | Wherever you choose to save it |

## Google Photos

Using Google Photos is optional. If you do:

- You sign in on Google's page, in your browser. The app never sees your Google password.
- The app asks for one permission: to read the photos you pick in Google's photo picker (`photospicker.mediaitems.readonly`). It can't see the rest of your library, and it can't change or delete anything in it.
- Google gives the app a temporary link, ID, file name and type for each item you pick. The app downloads the photos and skips any videos. When it finishes, it asks Google to delete the picking session.
- Each photo is saved as Google sends it, including any details Google leaves inside the file.

Photomosaic's use and transfer of information received from Google APIs adheres to the [Google API Services User Data Policy](https://developers.google.com/terms/api-services-user-data-policy), including the Limited Use requirements. Specifically, the app uses your Google Photos data only to build and save mosaics for you. It isn't sold, used for advertising, used to train AI models or read by me or anyone working for me.

## Who else handles your data

- **Google**, when you use Google Photos. Google sees your sign-in and the app's requests, and handles them under the [Google Privacy Policy](https://policies.google.com/privacy).
- **Your database provider**, if you connect the app to a Postgres database someone else runs. Your photos are sent there, and whoever runs it may be able to see them.
- **GitHub**, when you visit the project's page or report an issue, under the [GitHub Privacy Statement](https://docs.github.com/site-policy/privacy-policies/github-privacy-statement).

The app doesn't send your data anywhere else.

## Keeping it safe

The app connects to Google over an encrypted connection. It doesn't encrypt the photos in your database or the files in `.photomosaic`, so anyone who can open them can read them. The security of your computer and your database, including whether the database connection is encrypted, depends on how you set them up.

## Deleting your data

I don't hold any of your data, so you can delete all of it yourself:

- **Photos in memory:** close the app. **Edit → Clear Tiles** removes the tile photos sooner.
- **Saved Google photos:** the app has no delete button for these yet. Delete them from the `tile_photo` table in your database. This removes one collection:

  ```sql
  DELETE FROM tile_photo WHERE collection = 'your collection name';
  ```

  To remove every saved photo, run `DELETE FROM tile_photo;`. Any database backups keep their own copies.
- **Google sign-in:** delete the `.photomosaic/tokens` folder in your home folder, then remove the app's access in your [Google Account connections](https://myaccount.google.com/connections).
- **Saved mosaics:** delete the image files.

Deleting the app doesn't delete your saved photos, sign-in or mosaics. Removing the app's access at Google doesn't delete photos it already saved.

## Changes to this policy

If the app starts handling data differently, I'll update this page and the date at the top. Earlier versions stay in the project's [public history](https://github.com/tauasa/photomosaic/commits/main/PRIVACY.md).

## Questions

[Open an issue on GitHub](https://github.com/tauasa/photomosaic/issues). Issues are public, so don't include photos, passwords or other private details.
