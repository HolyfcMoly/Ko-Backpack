package com.backpacked.client.gui.screen;

import com.backpacked.common.UnlockableSlotMode;
import com.backpacked.config.BackpackedConfig;
import com.backpacked.config.ConfigFile;
import com.backpacked.config.ConfigValue;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Util;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/** Shows every option of the settings files */
public final class BackpackedConfigScreen extends Screen
{
    private static final int TEXT_COLOR = 0xFFE0E0E0;
    private static final int ERROR_COLOR = 0xFFFF5555;

    private final Screen parent;
    private final Map<ConfigFile, Map<ConfigFile.Entry, Object>> saved = new HashMap<>();
    private final Map<ConfigFile, Map<ConfigFile.Entry, Object>> changes = new HashMap<>();
    private final Map<ConfigFile.Entry, String> invalid = new HashMap<>();
    private ConfigFile selected;
    private Button doneButton;
    private OptionList list;

    public BackpackedConfigScreen(Screen parent)
    {
        super(Component.translatable("ko_backpacked.config.title"));
        this.parent = parent;
        for(ConfigFile file : BackpackedConfig.FILES)
        {
            this.saved.put(file, file.readValues());
            this.changes.put(file, new HashMap<>());
            if(this.selected == null && canEdit(file))
                this.selected = file;
        }
    }

    /** The settings of a remote server can only be changed on that server */
    private static boolean canEdit(ConfigFile file)
    {
        Minecraft client = Minecraft.getInstance();
        return BackpackedConfig.isClientFile(file) || client.level == null || client.getSingleplayerServer() != null;
    }

    @Override
    protected void init()
    {
        int rowWidth = Math.min(420, this.width - 40);
        int left = (this.width - rowWidth) / 2;

        this.addRenderableWidget(new StringWidget((this.width - this.font.width(this.title)) / 2, 6, this.font.width(this.title), 9, this.title, this.font));

        int tabWidth = (rowWidth - 4 * (BackpackedConfig.FILES.size() - 1)) / BackpackedConfig.FILES.size();
        int tabX = left;
        for(ConfigFile file : BackpackedConfig.FILES)
        {
            Button tab = this.addRenderableWidget(Button.builder(label(file.name()), button -> {
                this.selected = file;
                this.rebuildWidgets();
            }).bounds(tabX, 20, tabWidth, 20).build());
            tab.active = file != this.selected && canEdit(file);
            if(!canEdit(file))
                tab.setTooltip(Tooltip.create(Component.translatable("ko_backpacked.config.server_only")));
            tabX += tabWidth + 4;
        }

        this.list = this.addRenderableWidget(new OptionList(rowWidth));

        int buttonWidth = (rowWidth - 8) / 3;
        this.addRenderableWidget(Button.builder(Component.translatable("ko_backpacked.config.open_folder"),
                        button -> Util.getPlatform().openPath(FabricLoader.getInstance().getConfigDir()))
                .bounds(left, this.height - 26, buttonWidth, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose())
                .bounds(left + buttonWidth + 4, this.height - 26, buttonWidth, 20).build());
        this.doneButton = this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.save())
                .bounds(left + (buttonWidth + 4) * 2, this.height - 26, buttonWidth, 20).build());
        this.doneButton.active = this.invalid.isEmpty();
    }

    private void save()
    {
        for(ConfigFile file : BackpackedConfig.FILES)
        {
            Map<ConfigFile.Entry, Object> values = this.changes.get(file);
            if(values.isEmpty())
                continue;
            if(!BackpackedConfig.save(file, values))
            {
                this.doneButton.setMessage(Component.translatable("ko_backpacked.config.save_failed").withStyle(ChatFormatting.RED));
                return;
            }
            values.clear();
        }
        this.onClose();
    }

    @Override
    public void onClose()
    {
        this.minecraft.gui.setScreen(this.parent);
    }

    private Object value(ConfigFile.Entry entry)
    {
        Object change = this.changes.get(this.selected).get(entry);
        return change != null ? change : this.saved.get(this.selected).get(entry);
    }

    private void change(ConfigFile.Entry entry, Object value)
    {
        this.invalid.remove(entry);
        if(value.equals(this.saved.get(this.selected).get(entry)))
            this.changes.get(this.selected).remove(entry);
        else
            this.changes.get(this.selected).put(entry, value);
        this.doneButton.active = this.invalid.isEmpty();
    }

    private AbstractWidget createWidget(ConfigFile.Entry entry, int width)
    {
        Object value = this.value(entry);
        if(value instanceof Boolean bool)
            return CycleButton.onOffBuilder(bool).displayOnlyValue().create(0, 0, width, 20, this.label(entry), (button, v) -> this.change(entry, v));
        if(value instanceof Enum<?> enumeration)
            return this.createEnumButton(entry, enumeration, width);

        EditBox box = new EditBox(this.font, 0, 0, width, 18, this.label(entry));
        box.setMaxLength(16384);
        box.setValue(this.invalid.getOrDefault(entry, format(value)));
        box.setTextColor(this.invalid.containsKey(entry) ? ERROR_COLOR : TEXT_COLOR);
        box.moveCursorToStart(false);
        box.setResponder(text -> {
            Object parsed = entry.value().parse(text);
            box.setTextColor(parsed != null ? TEXT_COLOR : ERROR_COLOR);
            if(parsed != null)
            {
                this.change(entry, parsed);
                return;
            }
            this.invalid.put(entry, text);
            this.doneButton.active = false;
        });
        return box;
    }

    private AbstractWidget createEnumButton(ConfigFile.Entry entry, Enum<?> value, int width)
    {
        return new CycleButton.Builder<Enum<?>>(BackpackedConfigScreen::valueName, () -> value)
                .withValues(Arrays.<Enum<?>>asList(value.getDeclaringClass().getEnumConstants()))
                .displayOnlyValue()
                .create(0, 0, width, 20, this.label(entry), (button, v) -> this.change(entry, v));
    }

    private Tooltip createTooltip(ConfigFile.Entry entry)
    {
        ConfigValue<?> value = entry.value();
        MutableComponent text = Component.empty().append(this.label(entry).withStyle(ChatFormatting.YELLOW)).append("\n");
        // The comments are wrapped for the settings files and the long ones continue with examples
        String comment = entry.comment().strip().split("\n\\s*\n")[0].replaceAll("\n(?=[a-z(])", " ");
        text.append(Component.translatableWithFallback(this.key(entry.path()) + ".tooltip", comment));
        if(!value.getRange().isEmpty())
            text.append("\n").append(Component.translatable("ko_backpacked.config.range", value.getRange()).withStyle(ChatFormatting.GRAY));
        if(value.getDefault() instanceof List<?> list && list.size() > 5)
            return Tooltip.create(text);
        Component defaultName = value.getDefault() instanceof Boolean bool ? CommonComponents.optionStatus(bool)
                : value.getDefault() instanceof Enum<?> enumeration ? valueName(enumeration) : Component.literal(format(value.getDefault()));
        return Tooltip.create(text.append("\n").append(Component.translatable("ko_backpacked.config.default", defaultName).withStyle(ChatFormatting.GRAY)));
    }

    private MutableComponent label(ConfigFile.Entry entry)
    {
        return label(this.key(entry.path()).substring("ko_backpacked.config.".length()));
    }

    /** The three groups of unlock costs share their names */
    private String key(String path)
    {
        int index = path.indexOf("unlockCost");
        return "ko_backpacked.config." + (index != -1 ? path.substring(index) : this.selected.name() + "." + path);
    }

    private static MutableComponent label(String key)
    {
        return Component.translatableWithFallback("ko_backpacked.config." + key, humanise(key.substring(key.lastIndexOf('.') + 1)));
    }

    private static Component valueName(Enum<?> value)
    {
        return value instanceof UnlockableSlotMode mode ? Component.translatable(mode.getKey())
                : Component.translatableWithFallback("ko_backpacked.config.value." + value.name().toLowerCase(Locale.ROOT), humanise(value.name().toLowerCase(Locale.ROOT)));
    }

    /** maxLootMultiplier and wandering_trader to Max Loot Multiplier and Wandering Trader */
    private static String humanise(String name)
    {
        return Arrays.stream(name.replaceAll("([A-Z])", "_$1").split("_"))
                .map(word -> word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1).toLowerCase(Locale.ROOT))
                .collect(Collectors.joining(" "));
    }

    private static String format(Object value)
    {
        return value instanceof List<?> list ? list.stream().map(Object::toString).collect(Collectors.joining(", ")) : value.toString();
    }

    private final class OptionList extends ContainerObjectSelectionList<Row>
    {
        private final int rowWidth;

        private OptionList(int rowWidth)
        {
            super(BackpackedConfigScreen.this.minecraft, BackpackedConfigScreen.this.width, BackpackedConfigScreen.this.height - 78, 44, 24);
            this.rowWidth = rowWidth;
            ConfigFile file = BackpackedConfigScreen.this.selected;
            String section = "";
            for(ConfigFile.Entry entry : file.entries())
            {
                String path = entry.path().contains(".") ? entry.path().substring(0, entry.path().lastIndexOf('.')) : "";
                if(!path.equals(section))
                {
                    section = path;
                    this.addEntry(new Row(label(file.name() + "." + path).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), rowWidth));
                }
                this.addEntry(new Row(entry, rowWidth));
            }
        }

        @Override
        public int getRowWidth()
        {
            return this.rowWidth;
        }

        @Override
        protected int scrollBarX()
        {
            return this.getRowRight() + 6;
        }
    }

    private final class Row extends ContainerObjectSelectionList.Entry<Row>
    {
        private final StringWidget label;
        private final List<AbstractWidget> widgets;

        private Row(Component title, int width)
        {
            this.label = new StringWidget(title, BackpackedConfigScreen.this.font).setMaxWidth(width - 4);
            this.widgets = List.of(this.label);
        }

        private Row(ConfigFile.Entry entry, int width)
        {
            BackpackedConfigScreen screen = BackpackedConfigScreen.this;
            int valueWidth = width * 2 / 5;
            this.label = new StringWidget(screen.label(entry), screen.font).setMaxWidth(width - valueWidth - 34);
            AbstractWidget value = screen.createWidget(entry, valueWidth);
            Tooltip tooltip = screen.createTooltip(entry);
            this.label.setTooltip(tooltip);
            value.setTooltip(tooltip);
            Button reset = Button.builder(Component.literal("↺"), button -> {
                screen.change(entry, entry.value().getDefault());
                double scroll = screen.list.scrollAmount();
                screen.rebuildWidgets();
                screen.list.setScrollAmount(scroll);
            }).size(20, 20).tooltip(Tooltip.create(Component.translatable("controls.reset"))).build();
            this.widgets = List.of(this.label, value, reset);
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick)
        {
            this.label.setPosition(this.getContentX(), this.getContentYMiddle() - 4);
            int right = this.getContentRight();
            for(int i = this.widgets.size() - 1; i > 0; i--)
            {
                AbstractWidget widget = this.widgets.get(i);
                right -= widget.getWidth();
                widget.setPosition(right, this.getContentYMiddle() - widget.getHeight() / 2);
                right -= 4;
            }
            this.widgets.forEach(widget -> widget.extractRenderState(graphics, mouseX, mouseY, partialTick));
        }

        @Override
        public List<? extends GuiEventListener> children()
        {
            return this.widgets;
        }

        @Override
        public List<? extends NarratableEntry> narratables()
        {
            return this.widgets;
        }
    }
}
