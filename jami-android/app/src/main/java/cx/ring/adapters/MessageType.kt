/*
 *  Copyright (C) 2004-2025 Savoir-faire Linux Inc.
 *
 *  This program is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package cx.ring.adapters

import androidx.annotation.LayoutRes
import cx.ring.R

enum class MessageType(@LayoutRes val layout: Int) {
    INCOMING_FILE(R.layout.item_conv_file_peer),
    INCOMING_IMAGE(R.layout.item_conv_image_peer),
    INCOMING_AUDIO(R.layout.item_conv_audio_peer),
    INCOMING_VIDEO(R.layout.item_conv_video_peer),
    OUTGOING_FILE(R.layout.item_conv_file_me),
    OUTGOING_IMAGE(R.layout.item_conv_image_me),
    OUTGOING_AUDIO(R.layout.item_conv_audio_me),
    OUTGOING_VIDEO(R.layout.item_conv_video_me),
    CONTACT_EVENT(R.layout.item_conv_contact),
    INCOMING_CALL_INFORMATION(R.layout.item_conv_call_peer),
    OUTGOING_CALL_INFORMATION(R.layout.item_conv_call_me),
    ONGOING_GROUP_CALL(R.layout.item_conv_group_call),
    INCOMING_TEXT_MESSAGE(R.layout.item_conv_msg_peer),
    OUTGOING_TEXT_MESSAGE(R.layout.item_conv_msg_me),
    COLLAB_DOCUMENT(R.layout.item_conv_collab_doc),
    COMPOSING_INDICATION(R.layout.item_conv_composing),
    HEADER(R.layout.tv_header_blank),
    INVALID(-1);

    // Keep TV resources out of the phone enum initializer so R8 can drop them.
    @get:LayoutRes
    val tvLayout: Int
        get() = when (this) {
            INCOMING_FILE -> R.layout.item_conv_file_peer_tv
            INCOMING_IMAGE -> R.layout.item_conv_image_peer_tv
            INCOMING_AUDIO -> R.layout.item_conv_audio_peer_tv
            INCOMING_VIDEO -> R.layout.item_conv_video_peer_tv
            OUTGOING_FILE -> R.layout.item_conv_file_me_tv
            OUTGOING_IMAGE -> R.layout.item_conv_image_me_tv
            OUTGOING_AUDIO -> R.layout.item_conv_audio_me_tv
            OUTGOING_VIDEO -> R.layout.item_conv_video_me_tv
            CONTACT_EVENT -> R.layout.item_conv_contact_tv
            INCOMING_CALL_INFORMATION -> R.layout.item_conv_call_peer_tv
            OUTGOING_CALL_INFORMATION -> R.layout.item_conv_call_me_tv
            ONGOING_GROUP_CALL -> R.layout.item_conv_group_call_tv
            INCOMING_TEXT_MESSAGE -> R.layout.item_conv_msg_peer_tv
            OUTGOING_TEXT_MESSAGE -> R.layout.item_conv_msg_me_tv
            else -> layout
        }

    val isFile: Boolean
        get() = this == INCOMING_FILE || this == OUTGOING_FILE
    val isAudio: Boolean
        get() = this == INCOMING_AUDIO || this == OUTGOING_AUDIO
    val isVideo: Boolean
        get() = this == INCOMING_VIDEO || this == OUTGOING_VIDEO
    val isImage: Boolean
        get() = this == INCOMING_IMAGE || this == OUTGOING_IMAGE
    val transferType: TransferType
        get() = when {
            isFile -> TransferType.FILE
            isImage -> TransferType.IMAGE
            isAudio -> TransferType.AUDIO
            isVideo -> TransferType.VIDEO
            else -> TransferType.FILE
        }

    enum class TransferType { FILE, IMAGE, AUDIO, VIDEO }
}
