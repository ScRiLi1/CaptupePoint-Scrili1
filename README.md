# 🎯 Capture Point

<div align="center">

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-green.svg)
![Forge](https://img.shields.io/badge/Forge-47.2.0-orange.svg)
![Java](https://img.shields.io/badge/Java-17-blue.svg)
![License](https://img.shields.io/badge/License-MIT-yellow.svg)

*Bring the thrill of territorial combat to Minecraft!*

[Features](#-features) • [Installation](#-installation) • [How to Play](#-how-to-play) • [Building](#-building-from-source) • [Contributing](#-contributing)

</div>

---

## 📖 About

**Capture Point** is a Minecraft Forge mod that adds an exciting King-of-the-Hill style gamemode to your server. Fight for control over strategic points on the map, hold them against your enemies, and dominate the battlefield!

Perfect for PvP servers, mini-game networks, or just spicing up your survival world with competitive objectives.

## ✨ Features

- 🏰 **Strategic Capture Points** - Create custom capture zones anywhere in your world
- ⚔️ **Team-Based Combat** - Compete with friends or foes for territorial control
- 📊 **Live Progress Tracking** - Watch as capture points change hands in real-time
- 🎨 **Customizable** - Configure capture times, rewards, and point locations
- 🌐 **Multiplayer Ready** - Optimized for servers with full sync support
- 💾 **Persistent Data** - Capture progress saved automatically

## 🚀 Installation

### For Players

1. Download and install [Minecraft Forge 47.2.0+](https://files.minecraftforge.net/) for Minecraft 1.20.1
2. Download the latest release from [Releases](../../releases)
3. Place the `.jar` file in your `mods` folder
4. Launch Minecraft with the Forge profile
5. Enjoy! 🎮

### For Server Owners

1. Set up a Forge 1.20.1 server (Forge 47.2.0+)
2. Drop the mod into your server's `mods` folder
3. Start the server
4. Configure capture points (config will be generated on first run)

## 🎮 How to Play

1. **Find a Capture Point** - Look for designated zones in your world
2. **Stand in the Zone** - Enter the capture point area to begin capturing
3. **Hold Your Ground** - Stay alive and in the zone to maintain progress
4. **Contest Enemy Points** - Interrupt enemy captures by entering their zones
5. **Victory!** - Fully capture the point to claim it for your team

> 💡 **Tip**: The more teammates in the zone, the faster you capture!

## 🛠️ Building from Source

Want to contribute or build your own version? Here's how:

```bash
# Clone the repository
git clone https://github.com/yourusername/capture_point_scrili.git
cd capture_point_scrili

# Build with Gradle (Windows)
gradlew.bat build

# Build with Gradle (Linux/Mac)
./gradlew build
```

The compiled `.jar` will be in `build/libs/`

### Development Environment

```bash
# Generate IDE project files
gradlew.bat eclipse  # For Eclipse
gradlew.bat idea     # For IntelliJ IDEA

# Run the client for testing
gradlew.bat runClient
```

## 🤝 Contributing

Contributions are welcome! Whether it's:

- 🐛 Bug reports
- 💡 Feature suggestions
- 📝 Documentation improvements
- 🔧 Code contributions

Feel free to open an issue or submit a pull request!

### Development Guidelines

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📋 Requirements

- **Minecraft**: 1.20.1
- **Forge**: 47.2.0 or higher
- **Java**: 17+

## 📜 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🌟 Credits

Developed with ❤️ by Scrili

---

<div align="center">

**If you enjoy this mod, give it a ⭐ on GitHub!**

[Report Bug](../../issues) • [Request Feature](../../issues)

</div>
