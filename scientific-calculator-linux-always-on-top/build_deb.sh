#!/usr/bin/env bash
set -e
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PKG_NAME="tcs-scientific-calculator-always-on-top"
VERSION="1.0.1"
STAGE="$SCRIPT_DIR/dist/${PKG_NAME}_${VERSION}_all"

rm -rf "$STAGE"
mkdir -p "$STAGE/DEBIAN"
mkdir -p "$STAGE/opt/$PKG_NAME/assets"
mkdir -p "$STAGE/usr/local/bin"
mkdir -p "$STAGE/usr/share/applications"
mkdir -p "$STAGE/usr/share/icons/hicolor/128x128/apps"

cp "$SCRIPT_DIR/app.py" "$STAGE/opt/$PKG_NAME/"
cp "$SCRIPT_DIR/calculator_engine.py" "$STAGE/opt/$PKG_NAME/"
cp "$SCRIPT_DIR/assets/Sprite.png" "$STAGE/opt/$PKG_NAME/assets/"
cp "$SCRIPT_DIR/assets/app-icon.png" "$STAGE/usr/share/icons/hicolor/128x128/apps/$PKG_NAME.png"

cat > "$STAGE/usr/local/bin/$PKG_NAME" <<'EOF'
#!/usr/bin/env bash
exec python3 /opt/tcs-scientific-calculator-always-on-top/app.py "$@"
EOF
chmod 0755 "$STAGE/usr/local/bin/$PKG_NAME"

cat > "$STAGE/usr/share/applications/$PKG_NAME.desktop" <<'EOF'
[Desktop Entry]
Version=1.0
Type=Application
Name=TCS Scientific Calculator (Always on Top)
Comment=TCS iON Scientific Calculator Always on Top for Ubuntu & Kali Linux
Exec=/usr/local/bin/tcs-scientific-calculator-always-on-top
Icon=tcs-scientific-calculator-always-on-top
Terminal=false
Categories=Utility;Calculator;Science;
EOF

cat > "$STAGE/DEBIAN/control" <<EOF
Package: $PKG_NAME
Version: $VERSION
Section: utils
Priority: optional
Architecture: all
Depends: python3, python3-tk
Recommends: python3-pil, python3-pil.imagetk
Maintainer: Scientific Calculator Port
Description: TCS iON Scientific Calculator (Always on Top) for Ubuntu and Kali Linux
 Desktop port of the original TCS Scientific Calculator with an Always-on-Top
 pin toggle, trigonometric, hyperbolic, logarithmic, memory, and parenthesis support.
EOF

mkdir -p "$SCRIPT_DIR/dist"
dpkg-deb --build "$STAGE" "$SCRIPT_DIR/dist/${PKG_NAME}_${VERSION}_all.deb"
echo "Built: $SCRIPT_DIR/dist/${PKG_NAME}_${VERSION}_all.deb"
echo "Install with: sudo apt install ./dist/${PKG_NAME}_${VERSION}_all.deb"
