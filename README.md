<!-- Generated from readme.yml by LukeNeedham/ci-workflows (docs/readme.md). Edit readme.yml, not this file. -->
<p align="center">
  <img src="app-icon.png" width="128" alt="Wallet icon">
</p>

# Wallet

Keep your tickets in one place: share a PDF or an image to the app and it reads when the event is.

## Description

Wallet holds the tickets to concerts, trains, museums and the like, which usually arrive as PDFs or images. Share a ticket to the
app from your file manager or any other app, and Wallet copies it into its own storage and reads the title, the date and the time
from it. The ticket is shown next to what was read, so that you can compare the two and correct anything that is wrong before saving.

Each ticket has a type, grouped as Travel (bus, train, flight), Show (concert, theatre, cinema), Attraction (museum) or Other. Wallet guesses it from the
ticket, and a drop-down lets you pick another. Each type also has fields of its own (the airline and flight number of a flight, the platform and operator of a train, the stop of a bus, the length of a show), read from the ticket when it has them. A bus, a train or a flight also has the place it leaves from and the place it arrives at, each with a pin that opens it in Google Maps. Wallet finds where the places are and so their time zones, which gives the arrival time in the zone of the destination and the real length of the journey, flights across time zones included. That lookup needs the internet: only the names and addresses of the two places are sent (to OpenStreetMap's Nominatim and to Open-Meteo). Every field of a saved ticket can be edited later with the edit button.

Wallet also looks for the QR codes and barcodes of a ticket. A PDF that holds several tickets (one to a page) is counted: the ticket page says how many tickets the file has and the name of the person on each. A Codes button next to the Ticket button shows only the codes, one to a page, each under the name of the person it is for. The small codes of an advert on the ticket are left out. Tickets saved before this can be read again with the refresh button of the edit page.

A ticket's page has its title at the top, with a button to add the ticket to the calendar of the phone: the calendar app opens on an event with the title, the date and time in the time zone of the place (all day when the ticket has no time), the place, and a link that opens the ticket in Wallet again. The link is `https://www.lukeneedham.com/applink/wallet/ticket/<uuid>`, where the UUID is random, so it never points at another ticket.

The tickets to come are listed soonest first, and open full screen: swipe sideways between them, and pinch or double tap to zoom
in on a QR code. The day after its date a ticket moves to a page of previous tickets. Nothing is ever deleted.

## Screenshots

<img src="docs/screenshots/01-UpcomingPage.png" width="240" alt="Upcoming Page">
<img src="docs/screenshots/02-ImportPage.png" width="240" alt="Import Page">
<img src="docs/screenshots/03-EditPage.png" width="240" alt="Edit Page">
<img src="docs/screenshots/04-PreviousPage.png" width="240" alt="Previous Page">
<img src="docs/screenshots/05-SettingsPage.png" width="240" alt="Settings Page">

## Getting started as a user

1. Install the latest build from the [AppHub](https://www.lukeneedham.com/apphub) app, or download the APK from the [Releases](https://github.com/LukeNeedham/Wallet/releases) page.
2. Download a ticket, long press it in your file manager, tap Share and choose Wallet.
3. Check the title, the type, the date and the time that were read from the ticket, fix any that are wrong, and save.

Requires Android 8.0 (API 26) or newer.

## Getting started as a developer

Requirements: JDK 17 and the Android SDK (platform 36), for example through Android Studio.

```
git clone https://github.com/LukeNeedham/Wallet.git
cd Wallet
./gradlew assembleDebug    # the APK is in app/build/outputs/apk/debug/
./gradlew test             # unit tests
```

Every pull request is built by CI, which comments on it with a link to install the APK.

Like all my apps, it follows the shared architecture and conventions (single activity, Jetpack Compose, Navigation 3, MVVM with every page split into a `Page` and a `PageContent`, Koin): see [ci-workflows](https://github.com/LukeNeedham/ci-workflows/blob/main/docs/new-app.md).

## Wishlist

What is wanted next is in the [wishlist](https://github.com/LukeNeedham/Wallet/tree/main/wishlist), one Markdown file per idea.

## License

All rights reserved. See [LICENSE](LICENSE).
