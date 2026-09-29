# UNS App Features Guide

UNS App provides a rich, immersive Quranic audio listening and reading experience.

---

## 🎧 1. Advanced Audio Player & MiniPlayer
- **Persistent MiniPlayer**: Appears at the bottom of all screens for quick playback control (Play, Pause, Next, Previous).
- **Full PlayerScreen**: Displays reciter artwork, track/album info, advanced controls, and a direct button to verse synchronization.
- **Interactive Waveform Progress**: Visual audio wave progress indicator.
- **Background Audio**: Seamless background playback support when the app is minimized or the screen is locked (`Media3/ExoPlayer` on Android, `AVPlayer` on iOS).

---

## 📖 2. Real-Time Verse Timing & Lyrics (`LyricsScreen`)
- Displays Quranic text synchronized in real-time with audio recitation, highlighting the current verse (`VerseTiming`) for effortless following.

---

## 🎙️ 3. Reciters & Albums Browsing
- Browse reciters supporting various riwayat (Hafs, Warsh, etc.).
- Explore Quranic albums and track lists (`ReciterDetailScreen` and `AlbumDetailScreen`).

---

## 📚 4. Library & Custom Playlists
- **Favorite Tracks**: Save and manage favorite surahs and recitations for instant access.
- **Custom Playlists (`CreateListBottomSheet`)**: Create personal playlists tailored to your listening preferences.

---

## 🔍 5. Smart Search & Search History
- Fast global search across reciters, albums, and tracks.
- Efficient paging support (`Paging 3 KMP`) for smooth handling of large data lists.

---

## ⚙️ 7. Settings & Customization
- **Dark & Light Mode**: Full theme customization.
- **Multi-Language Support**: Easily switch languages via `MoreScreen`.
