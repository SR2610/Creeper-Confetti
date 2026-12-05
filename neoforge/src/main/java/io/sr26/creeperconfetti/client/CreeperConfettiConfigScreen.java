package io.sr26.creeperconfetti.client;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.stream.Collectors;

public final class CreeperConfettiConfigScreen {
    private static final String COLOR_COMBOS_KEY = "colorCombos";
    private static final String SECTION_FORMAT = "neoforge.configuration.uitext.section";
    private static final String SECTION_BUTTON_TEXT = "neoforge.configuration.uitext.sectiontext";
    private static final String CRUMB_FORMAT = "neoforge.configuration.uitext.breadcrumb.order";

    private CreeperConfettiConfigScreen() {}

    public static Screen createSectionScreen(ConfigurationScreen parent, ModConfig.Type type, ModConfig modConfig, Component title) {
        return new SectionScreen(parent, type, modConfig, title);
    }

    private static List<Integer> parseColors(String comboString) {
        List<Integer> colors = new ArrayList<>();
        if (comboString != null && !comboString.isBlank()) {
            for (String part : comboString.split(",")) {
                String cleaned = part.trim().replace("#", "");
                if (!cleaned.isEmpty()) {
                    try {
                        colors.add(Integer.parseInt(cleaned, 16) & 0xFFFFFF);
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        if (colors.isEmpty()) {
            colors.add(0xFFFFFF);
        }
        return colors;
    }

    private static String formatColors(List<Integer> colors) {
        return colors.stream()
                .map(c -> String.format(Locale.ROOT, "#%06X", c & 0xFFFFFF))
                .collect(Collectors.joining(","));
    }

    private static class SectionScreen extends ConfigurationScreen.ConfigurationSectionScreen {
        public SectionScreen(Screen parent, ModConfig.Type type, ModConfig modConfig, Component title) {
            super(parent, type, modConfig, title);
        }

        protected SectionScreen(Context parentContext, Screen parent, Map<String, Object> valueSpecs, String key,
                                Set<? extends UnmodifiableConfig.Entry> entrySet, Component title) {
            super(parentContext, parent, valueSpecs, key, entrySet, title);
        }

        @Override
        protected Element createSection(String key, UnmodifiableConfig subconfig, UnmodifiableConfig subsection) {
            if (subconfig.isEmpty()) {
                return null;
            }
            return new Element(
                    Component.translatable(SECTION_FORMAT, getTranslationComponent(key)),
                    getTooltipComponent(key, null),
                    Button.builder(
                            Component.translatable(SECTION_FORMAT, Component.translatable(SECTION_BUTTON_TEXT)),
                            button -> minecraft.gui.setScreen(sectionCache.computeIfAbsent(
                                    key,
                                    k -> new SectionScreen(context, this, subconfig.valueMap(), key, subsection.entrySet(), Component.translatable(getTranslationKey(key))).rebuild()
                            ))
                    )
                            .tooltip(Tooltip.create(getTooltipComponent(key, null)))
                            .width(Button.DEFAULT_WIDTH)
                            .build(),
                    false
            );
        }

        @SuppressWarnings("unchecked")
        @Override
        @Nullable
        protected <T> Element createList(String key, ModConfigSpec.ListValueSpec spec, ModConfigSpec.ConfigValue<List<T>> list) {
            if (COLOR_COMBOS_KEY.equals(key)) {
                ModConfigSpec.ConfigValue<List<String>> stringList = (ModConfigSpec.ConfigValue<List<String>>) (Object) list;
                return new Element(
                        Component.translatable(SECTION_FORMAT, getTranslationComponent(key)),
                        getTooltipComponent(key, null),
                        Button.builder(
                                Component.translatable(SECTION_FORMAT, Component.translatable(SECTION_BUTTON_TEXT)),
                                button -> minecraft.gui.setScreen(sectionCache.computeIfAbsent(
                                        key,
                                        k -> new ColorCombosListScreen(
                                                Context.list(context, this),
                                                key,
                                                Component.translatable(CRUMB_FORMAT, this.getTitle(), ConfigurationScreen.CRUMB_SEPARATOR, getTranslationComponent(key)),
                                                spec,
                                                stringList
                                        ).rebuildList()
                                ))
                        )
                                .tooltip(Tooltip.create(getTooltipComponent(key, null)))
                                .build(),
                        false
                );
            }
            return super.createList(key, spec, list);
        }
    }

    private static class ColorCombosListScreen extends ConfigurationScreen.ConfigurationListScreen<String> {
        public ColorCombosListScreen(Context context, String key, Component title, ModConfigSpec.ListValueSpec spec,
                                     ModConfigSpec.ConfigValue<List<String>> valueList) {
            super(context, key, title, spec, valueList);
        }

        public ConfigurationScreen.ConfigurationSectionScreen rebuildList() {
            return super.rebuild();
        }

        @Override
        protected Element createStringListValue(int idx, String value) {
            ColorComboSwatchButton button = new ColorComboSwatchButton(
                    0, 0, Button.DEFAULT_WIDTH, Button.DEFAULT_HEIGHT,
                    parseColors(value),
                    btn -> minecraft.gui.setScreen(new ColorComboEditorScreen(
                            this,
                            parseColors(cfgList.get(idx)),
                            updatedColors -> {
                                String oldValue = cfgList.get(idx);
                                String newValue = formatColors(updatedColors);
                                if (!newValue.equals(oldValue)) {
                                    undoManager.add(
                                            v -> {
                                                cfgList.set(idx, v);
                                                onChanged(key);
                                            },
                                            newValue,
                                            v -> {
                                                cfgList.set(idx, v);
                                                onChanged(key);
                                            },
                                            oldValue
                                    );
                                    rebuild();
                                }
                            }
                    ))
            );
            button.setTooltip(Tooltip.create(Component.literal(value)));
            return new Element(Component.empty(), Component.empty(), button, false);
        }
    }

    private static class ColorComboSwatchButton extends Button {
        private final List<Integer> colors;

        public ColorComboSwatchButton(int x, int y, int width, int height, List<Integer> colors, OnPress onPress) {
            super(x, y, width, height, Component.empty(), onPress, DEFAULT_NARRATION);
            this.colors = colors;
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
            this.extractDefaultSprite(graphics);
            int pad = 3;
            int innerX = this.getX() + pad;
            int innerY = this.getY() + pad;
            int innerW = this.getWidth() - pad * 2;
            int innerH = this.getHeight() - pad * 2;
            int count = Math.max(1, colors.size());

            for (int i = 0; i < count; i++) {
                int x0 = innerX + (i * innerW) / count;
                int x1 = innerX + ((i + 1) * innerW) / count;
                graphics.fill(x0, innerY, x1, innerY + innerH, 0xFF000000 | (colors.get(i) & 0xFFFFFF));
            }
            graphics.outline(innerX, innerY, innerW, innerH, this.isHoveredOrFocused() ? 0xFFFFFFFF : 0xFF202020);
        }
    }

    private static class ColorComboEditorScreen extends Screen {
        private static final int MAX_SWATCHES = 12;

        private final Screen parent;
        private final List<Integer> colors;
        private final Consumer<List<Integer>> onSave;

        private int selectedIndex = 0;
        private boolean updatingControls = false;

        private ColorChannelSlider redSlider;
        private ColorChannelSlider greenSlider;
        private ColorChannelSlider blueSlider;
        private EditBox hexBox;
        private Button addColorButton;
        private Button removeColorButton;

        public ColorComboEditorScreen(Screen parent, List<Integer> initialColors, Consumer<List<Integer>> onSave) {
            super(Component.translatable("creeperconfetti.configuration.colorPicker.title"));
            this.parent = parent;
            this.colors = new ArrayList<>(initialColors);
            if (this.colors.isEmpty()) {
                this.colors.add(0xFFFFFF);
            }
            this.onSave = onSave;
        }

        private int getSelectedColor() {
            return colors.get(selectedIndex) & 0xFFFFFF;
        }

        private void setSelectedColor(int rgb) {
            colors.set(selectedIndex, rgb & 0xFFFFFF);
        }

        @Override
        protected void init() {
            this.clearWidgets();
            int centerX = this.width / 2;

            // Swatch row at the top
            int swatchSize = 22;
            int swatchGap = 4;
            int totalSwatchWidth = colors.size() * swatchSize + Math.max(0, colors.size() - 1) * swatchGap;
            int startX = centerX - totalSwatchWidth / 2;
            int swatchY = 38;

            for (int i = 0; i < colors.size(); i++) {
                final int idx = i;
                addRenderableWidget(new SwatchSelectButton(
                        startX + i * (swatchSize + swatchGap),
                        swatchY,
                        swatchSize,
                        swatchSize,
                        () -> colors.get(idx),
                        () -> selectedIndex == idx,
                        btn -> selectSwatch(idx)
                ));
            }

            // Add / Remove color buttons
            int btnY = swatchY + swatchSize + 8;
            addColorButton = addRenderableWidget(Button.builder(
                    Component.translatable("creeperconfetti.configuration.colorPicker.addColor"),
                    btn -> {
                        if (colors.size() < MAX_SWATCHES) {
                            colors.add(getSelectedColor());
                            selectedIndex = colors.size() - 1;
                            init();
                        }
                    }
            ).bounds(centerX - 104, btnY, 100, 20).build());
            addColorButton.active = colors.size() < MAX_SWATCHES;

            removeColorButton = addRenderableWidget(Button.builder(
                    Component.translatable("creeperconfetti.configuration.colorPicker.removeColor"),
                    btn -> {
                        if (colors.size() > 1) {
                            colors.remove(selectedIndex);
                            if (selectedIndex >= colors.size()) {
                                selectedIndex = colors.size() - 1;
                            }
                            init();
                        }
                    }
            ).bounds(centerX + 4, btnY, 100, 20).build());
            removeColorButton.active = colors.size() > 1;

            // RGB Sliders + Hex EditBox (right of the large color preview)
            int pickerTop = btnY + 34;
            int sliderX = centerX - 30;
            int sliderWidth = 150;

            redSlider = addRenderableWidget(new ColorChannelSlider(
                    sliderX, pickerTop, sliderWidth, 20,
                    "creeperconfetti.configuration.colorPicker.red",
                    ColorChannel.RED,
                    this::getSelectedColor,
                    val -> {
                        int c = getSelectedColor();
                        setSelectedColor((val << 16) | (c & 0x00FFFF));
                        syncHexFromSelected();
                    }
            ));

            greenSlider = addRenderableWidget(new ColorChannelSlider(
                    sliderX, pickerTop + 24, sliderWidth, 20,
                    "creeperconfetti.configuration.colorPicker.green",
                    ColorChannel.GREEN,
                    this::getSelectedColor,
                    val -> {
                        int c = getSelectedColor();
                        setSelectedColor((c & 0xFF00FF) | (val << 8));
                        syncHexFromSelected();
                    }
            ));

            blueSlider = addRenderableWidget(new ColorChannelSlider(
                    sliderX, pickerTop + 48, sliderWidth, 20,
                    "creeperconfetti.configuration.colorPicker.blue",
                    ColorChannel.BLUE,
                    this::getSelectedColor,
                    val -> {
                        int c = getSelectedColor();
                        setSelectedColor((c & 0xFFFF00) | val);
                        syncHexFromSelected();
                    }
            ));

            hexBox = addRenderableWidget(new EditBox(
                    this.font,
                    sliderX, pickerTop + 74, sliderWidth, 20,
                    Component.translatable("creeperconfetti.configuration.colorPicker.hex")
            ));
            hexBox.setMaxLength(7);
            hexBox.setResponder(text -> {
                if (updatingControls) {
                    return;
                }
                String cleaned = text.trim().replace("#", "");
                if (cleaned.length() == 6) {
                    try {
                        int parsed = Integer.parseInt(cleaned, 16) & 0xFFFFFF;
                        setSelectedColor(parsed);
                        syncSlidersFromSelected();
                        hexBox.setTextColor(0xFFFFFFFF);
                        return;
                    } catch (NumberFormatException ignored) {
                    }
                }
                hexBox.setTextColor(0xFFFF5555);
            });

            syncSlidersFromSelected();
            syncHexFromSelected();

            // Footer Cancel / Done
            int footerY = this.height - 28;
            addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, btn -> onClose())
                    .bounds(centerX - 104, footerY, 100, 20).build());
            addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, btn -> {
                onSave.accept(new ArrayList<>(colors));
                onClose();
            }).bounds(centerX + 4, footerY, 100, 20).build());
        }

        private void selectSwatch(int index) {
            selectedIndex = index;
            syncSlidersFromSelected();
            syncHexFromSelected();
        }

        private void syncSlidersFromSelected() {
            updatingControls = true;
            try {
                int rgb = getSelectedColor();
                redSlider.setChannelValue((rgb >> 16) & 0xFF);
                greenSlider.setChannelValue((rgb >> 8) & 0xFF);
                blueSlider.setChannelValue(rgb & 0xFF);
            } finally {
                updatingControls = false;
            }
        }

        private void syncHexFromSelected() {
            updatingControls = true;
            try {
                hexBox.setValue(String.format(Locale.ROOT, "#%06X", getSelectedColor()));
                hexBox.setTextColor(0xFFFFFFFF);
            } finally {
                updatingControls = false;
            }
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
            super.extractRenderState(graphics, mouseX, mouseY, a);

            int centerX = this.width / 2;
            graphics.centeredText(this.font, this.title, centerX, 14, 0xFFFFFFFF);

            // Large live color preview box (left of the RGB sliders)
            int previewX = centerX - 120;
            int previewY = 102;
            int previewSize = 68;
            graphics.fill(previewX, previewY, previewX + previewSize, previewY + previewSize, 0xFF000000 | getSelectedColor());
            graphics.outline(previewX, previewY, previewSize, previewSize, 0xFFFFFFFF);

            // Full combo preview strip below the large swatch
            int stripY = previewY + previewSize + 6;
            int stripH = 20;
            int count = Math.max(1, colors.size());
            for (int i = 0; i < count; i++) {
                int x0 = previewX + (i * previewSize) / count;
                int x1 = previewX + ((i + 1) * previewSize) / count;
                graphics.fill(x0, stripY, x1, stripY + stripH, 0xFF000000 | (colors.get(i) & 0xFFFFFF));
            }
            graphics.outline(previewX, stripY, previewSize, stripH, 0xFFAAAAAA);
        }

        @Override
        public void onClose() {
            minecraft.gui.setScreen(parent);
        }
    }

    private static class SwatchSelectButton extends Button {
        private final IntSupplier colorSupplier;
        private final java.util.function.BooleanSupplier selectedSupplier;

        public SwatchSelectButton(int x, int y, int width, int height, IntSupplier colorSupplier,
                                  java.util.function.BooleanSupplier selectedSupplier, OnPress onPress) {
            super(x, y, width, height, Component.empty(), onPress, DEFAULT_NARRATION);
            this.colorSupplier = colorSupplier;
            this.selectedSupplier = selectedSupplier;
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
            boolean selected = selectedSupplier.getAsBoolean();
            int x = this.getX();
            int y = this.getY();
            int w = this.getWidth();
            int h = this.getHeight();
            graphics.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xFF000000 | (colorSupplier.getAsInt() & 0xFFFFFF));
            int borderColor = selected ? 0xFFFFFFFF : (this.isHoveredOrFocused() ? 0xFFCCCCCC : 0xFF333333);
            graphics.outline(x, y, w, h, borderColor);
            if (selected) {
                graphics.outline(x + 1, y + 1, w - 2, h - 2, 0xFF000000);
            }
        }
    }

    private enum ColorChannel {
        RED, GREEN, BLUE
    }

    private static class ColorChannelSlider extends AbstractSliderButton {
        private final String translationKey;
        private final ColorChannel channel;
        private final IntSupplier currentRgbSupplier;
        private final IntConsumer onChannelChange;

        public ColorChannelSlider(int x, int y, int width, int height, String translationKey,
                                  ColorChannel channel, IntSupplier currentRgbSupplier, IntConsumer onChannelChange) {
            super(x, y, width, height, Component.empty(), 0.0);
            this.translationKey = translationKey;
            this.channel = channel;
            this.currentRgbSupplier = currentRgbSupplier;
            this.onChannelChange = onChannelChange;
            updateMessage();
        }

        public void setChannelValue(int channelVal) {
            this.value = Math.clamp(channelVal / 255.0, 0.0, 1.0);
            updateMessage();
        }

        private int getChannelValue() {
            return (int) Math.round(this.value * 255.0);
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Component.translatable(translationKey, getChannelValue()));
        }

        @Override
        protected void applyValue() {
            onChannelChange.accept(getChannelValue());
        }

        @Override
        public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
            int x = this.getX();
            int y = this.getY();
            int w = this.getWidth();
            int h = this.getHeight();
            int baseRgb = currentRgbSupplier.getAsInt() & 0xFFFFFF;

            // Draw live color gradient bar for this channel
            int innerX = x + 1;
            int innerY = y + 1;
            int innerW = w - 2;
            int innerH = h - 2;
            int steps = 32;
            for (int i = 0; i < steps; i++) {
                int x0 = innerX + (i * innerW) / steps;
                int x1 = innerX + ((i + 1) * innerW) / steps;
                int v = (i * 255) / (steps - 1);
                int rgb = switch (channel) {
                    case RED -> (v << 16) | (baseRgb & 0x00FFFF);
                    case GREEN -> (baseRgb & 0xFF00FF) | (v << 8);
                    case BLUE -> (baseRgb & 0xFFFF00) | v;
                };
                graphics.fill(x0, innerY, x1, innerY + innerH, 0xFF000000 | rgb);
            }

            // Border
            graphics.outline(x, y, w, h, this.isHoveredOrFocused() ? 0xFFFFFFFF : 0xFF202020);

            // Slider thumb
            int handleX = x + (int) (this.value * (w - 6));
            graphics.fill(handleX, y + 1, handleX + 6, y + h - 1, 0xFFFFFFFF);
            graphics.outline(handleX, y + 1, 6, h - 2, 0xFF000000);

            // Centered label with shadow
            this.extractScrollingStringOverContents(
                    graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE),
                    this.getMessage(),
                    2
            );
            this.handleCursor(graphics);
        }
    }
}
