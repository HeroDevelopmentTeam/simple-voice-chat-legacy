package de.maxhenkel.voicechat.gui;

import de.maxhenkel.voicechat.api.Group;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public enum GroupType {
    NORMAL(new TranslatableText("message.voicechat.group_type.normal"), new TranslatableText("message.voicechat.group_type.normal.description"), Group.Type.NORMAL),
    OPEN(new TranslatableText("message.voicechat.group_type.open"), new TranslatableText("message.voicechat.group_type.open.description"), Group.Type.OPEN),
    ISOLATED(new TranslatableText("message.voicechat.group_type.isolated"), new TranslatableText("message.voicechat.group_type.isolated.description"), Group.Type.ISOLATED);

    private final Text translation;
    private final Text description;
    private final Group.Type type;

    GroupType(Text translation, Text description, Group.Type type) {
        this.translation = translation;
        this.description = description;
        this.type = type;
    }

    public Text getTranslation() {
        return translation;
    }

    public Text getDescription() {
        return description;
    }

    public Group.Type getType() {
        return type;
    }

    public static GroupType fromType(Group.Type type) {
        for (GroupType groupType : values()) {
            if (groupType.getType() == type) {
                return groupType;
            }
        }
        return NORMAL;
    }

}
