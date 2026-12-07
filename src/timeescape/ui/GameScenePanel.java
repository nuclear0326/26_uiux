@Override
protected void paintComponent(Graphics g) {
    effectRepaint.frameStarted();
    super.paintComponent(g);

    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(
        RenderingHints.KEY_INTERPOLATION,
        RenderingHints.VALUE_INTERPOLATION_BILINEAR
    );
    g2.setRenderingHint(
        RenderingHints.KEY_RENDERING,
        RenderingHints.VALUE_RENDER_QUALITY
    );

    Rectangle r = displayRect();
    BufferedImage image = ImageAssets.background(era);

    // 화면 해상도에 맞춰 배경 이미지를 캐싱한다.
    int pixelW = (int) Math.ceil(
        r.width * Math.abs(g2.getTransform().getScaleX())
    );
    int pixelH = (int) Math.ceil(
        r.height * Math.abs(g2.getTransform().getScaleY())
    );

    if (era == Era.PRESENT && lightLevel < 1) {
        g2.drawImage(
            offBackgroundCache.get(ImageAssets.presentOff(), pixelW, pixelH),
            r.x, r.y, r.width, r.height, null
        );

        if (lightLevel > 0) {
            g2.setComposite(
                java.awt.AlphaComposite.SrcOver.derive(lightLevel)
            );
            g2.drawImage(
                backgroundCache.get(image, pixelW, pixelH),
                r.x, r.y, r.width, r.height, null
            );
            g2.setComposite(java.awt.AlphaComposite.SrcOver);
        }
    } else {
        g2.drawImage(
            backgroundCache.get(image, pixelW, pixelH),
            r.x, r.y, r.width, r.height, null
        );
    }

    // 배경 효과는 이미지 좌표에 맞춰 그린다.
    Graphics2D overlay = (Graphics2D) g2.create();
    overlay.translate(r.x, r.y);
    overlay.scale(
        r.width / (double) IMAGE_W,
        r.height / (double) IMAGE_H
    );
    overlay.setRenderingHint(
        RenderingHints.KEY_ANTIALIASING,
        RenderingHints.VALUE_ANTIALIAS_ON
    );

    backgroundMotion.draw(
        overlay, era, backgroundMotionSeconds, lightLevel
    );

    if (era == Era.PRESENT) {
        windowWeather.draw(
            overlay,
            weatherSeconds,
            weatherSeconds - lightningAt,
            lightLevel
        );
    }

    paintContrast(overlay);

    if (revealContrast > 0) {
        for (Hotspot zone : HotspotCatalog.of(era)) {
            if (hint(zone) == timeescape.scene.InteractionHint.READY) {
                paintParticles(overlay, zone, revealContrast);
            }
        }
    } else if (
        fadingZone != null
        && glow > 0f
        && hint(fadingZone) == timeescape.scene.InteractionHint.READY
    ) {
        paintParticles(overlay, fadingZone, glow * .65f);
    }

    overlay.dispose();

    // 이후 UI 요소는 화면 좌표로 그려 글자 크기를 유지한다.
    g2.setRenderingHint(
        RenderingHints.KEY_ANTIALIASING,
        RenderingHints.VALUE_ANTIALIAS_ON
    );
    g2.setRenderingHint(
        RenderingHints.KEY_TEXT_ANTIALIASING,
        RenderingHints.VALUE_TEXT_ANTIALIAS_ON
    );

    // 현재 시대 표시
    String eraName = switch (era) {
        case PAST -> "과거";
        case PRESENT -> "현재";
        case FUTURE -> "미래";
    };

    Color eraColor = switch (era) {
        case PAST -> new Color(255, 204, 121);
        case PRESENT -> new Color(158, 245, 210);
        case FUTURE -> new Color(151, 219, 255);
    };

    int badgeX = r.x + 20;
    int badgeY = r.y + 20;

    g2.setFont(new Font("맑은 고딕", Font.BOLD, 17));
    String eraText = "시대  ·  " + eraName;
    int badgeWidth = g2.getFontMetrics().stringWidth(eraText) + 28;

    g2.setColor(new Color(5, 12, 20, 220));
    g2.fillRoundRect(badgeX, badgeY, badgeWidth, 38, 14, 14);

    g2.setColor(eraColor);
    g2.drawRoundRect(badgeX, badgeY, badgeWidth, 38, 14, 14);

    g2.setColor(Color.WHITE);
    g2.drawString(eraText, badgeX + 14, badgeY + 25);

    // 상호작용 조작 안내
    String controlText = revealHeld
        ? "키를 놓으면 강조 표시가 사라집니다"
        : "Shift / 휠 클릭: 상호작용 가능한 사물 표시";

    g2.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
    int hintWidth = g2.getFontMetrics().stringWidth(controlText) + 24;
    int hintX = r.x + 20;
    int hintY = r.y + r.height - 48;

    g2.setColor(new Color(5, 12, 20, 210));
    g2.fillRoundRect(hintX, hintY, hintWidth, 32, 12, 12);

    g2.setColor(new Color(230, 238, 245));
    g2.drawString(controlText, hintX + 12, hintY + 21);

    // 마우스를 올린 오브젝트의 이름표
    if (!revealHeld && hovered != null) {
        paintObjectLabel(g2, hovered, r);
    }

    g2.dispose();
}
