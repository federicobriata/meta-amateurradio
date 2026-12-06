# Some Rights Reserved. 2026 Federico Pietro Briata
#
# Licensed under the GNU General Public License (GPL) version 2 or later
# and the 3-Clause BSD License.

# Sourced by hostapd-apup and apup-watchdog, not executed.

. @SYSCONFDIR@/hostapd-apup/hostapd-apup.conf

MESH_PROTO=${MESH_PROTO:-batman-iv}
MESH_STATE_DIR=/run/hostapd-apup
MESH_STATE_FILE=$MESH_STATE_DIR/mesh_proto
RADIOS_FILE=$MESH_STATE_DIR/radios

# The first radio is set with WIFI_IF, WIFI_CHANNEL, ...; the second and the third one with the same names and 2 or 3 appended
# $1: setting, $2: radio number; empty when the setting is not set for that radio
radio_get() {
    if [ "$2" = 1 ]; then
        eval "printf '%s' \"\${$1:-}\""
    else
        eval "printf '%s' \"\${$1$2:-}\""
    fi
}

# As radio_get, but a setting that is not set for the radio follows the first radio
radio_get_or_first() {
    radio_value=$(radio_get "$1" "$2")
    if [ -z "$radio_value" ]; then
        radio_value=$(radio_get "$1" 1)
    fi
    printf '%s' "$radio_value"
}

# Prefix of the peer interfaces hostapd creates on a radio; an interface name has at most 15 characters, the peer number included
radio_prefix() {
    radio_value=$(radio_get APUPEER_PREFIX "$1")
    if [ -z "$radio_value" ]; then
        radio_value="$(radio_get WIFI_IF "$1").w29-up"
    fi
    printf '%s' "$radio_value"
}

# The radios that prepare brought up, so that stop and the watchdog still follow them after the configuration changed
active_radios() {
    cat "$RADIOS_FILE" 2>/dev/null || echo 1
}

load_addresses() {
    PHY_MAC=$(cat "/sys/class/net/$WIFI_IF/address")
    if [ -z "${NODE_IP:-}" ]; then
        MAC5=$(printf '%s\n' "$PHY_MAC" | cut -d: -f5)
        MAC6=$(printf '%s\n' "$PHY_MAC" | cut -d: -f6)
        NODE_IP="$NET_PREFIX.$(printf '%d' "0x$MAC5").$(printf '%d' "0x$MAC6")"
    fi
}

# Optional hooks, a backend overrides them when it needs them
mesh_start() { :; }
mesh_info() { :; }

# The protocol that prepare started, so stop and the watchdog still follow it after the configuration changed
mesh_active_proto() {
    cat "$MESH_STATE_FILE" 2>/dev/null || echo "$MESH_PROTO"
}

mesh_load() {
    case "$1" in
        ''|*[!a-z0-9-]*)
            echo "Invalid MESH_PROTO: $1" >&2
            exit 1
            ;;
    esac
    if [ ! -f "@LIBEXECDIR@/hostapd-apup/mesh-$1.sh" ]; then
        echo "Unknown MESH_PROTO: $1" >&2
        exit 1
    fi
    . "@LIBEXECDIR@/hostapd-apup/mesh-$1.sh"
}
