SUMMARY = "Linux 7.2 cfg80211, mac80211 and ath12k backported to the 6.6 kernel"
DESCRIPTION = "The OpenWrt backports 7.2 tree (Linux 7.2 wireless stack and drivers plus a \
compat layer) built out of tree. It gives the 6.6 kernel the ath12k driver with 4-address \
support, which the in-tree ath12k does not have."
HOMEPAGE = "https://github.com/openwrt/backports"
SECTION = "kernel/modules"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://COPYING;md5=6bc538ed5bd9a7fc9398086aedcd7e46"

# The build/ and ath12k/ patches are the ones OpenWrt applies to this tarball (main 04be4407556).
SRC_URI = " \
    https://github.com/openwrt/backports/releases/download/backports-v${PV}/backports-${PV}.tar.zst \
    file://build/000-fix_kconfig.patch \
    file://build/001-fix_build.patch \
    file://build/002-change_allconfig.patch \
    file://build/003-remove_bogus_modparams.patch \
    file://build/004-fix-kconf-compiling.patch \
    file://build/005-fix-kconf-warnings.patch \
    file://build/006-crypto_aes.patch \
    file://build/012-kernel_build_check.patch \
    file://build/020-intel-mld-compile.patch \
    file://build/100-backports-drop-QRTR-and-MHI.patch \
    file://build/120-backport-fix-unaligned.h-header-location.patch \
    file://build/140-trace_backport.patch \
    file://build/150-sysfs-backport.patch \
    file://build/200-iwlwifi_thermal_backport.patch \
    file://build/210-wireless_netns_local_backport.patch \
    file://build/220-brcmfmac_usb_driver_backport.patch \
    file://build/300-backports-handle-genlmsg_multicast_allns-upstream-ba.patch \
    file://build/400-restore-old-debugfs_fops.patch \
    file://build/410-mac80211-convert-short-fops-to-debugfs-files.patch \
    file://ath12k/001-v7.4-wifi-ath12k-support-calibration-variant-from-device-.patch \
    file://ath12k/100-ath12k-prevent-ltssm-startup-crash.patch \
    file://ath12k/102-wifi-ath12k-limit-WMI_SCAN_CHAN_LIST_CMDID-arg.patch \
    file://ath12k/103-wifi-ath12k-fix-5GHz-operation-on-wideband-QCN.patch \
    file://ath12k/104-wifi-ath12k-fix-regulatory-range-for-wideband-radios.patch \
    file://ath12k/105-wifi-ath12k-assign-device-id-from-the-WSI-index.patch \
    file://ath12k/108-wifi-ath12k-skip-unknown-DMA-capabilities-without-holes.patch \
    file://ath12k/109-wifi-ath12k-read-split-PHY-topology-when-OTP-is-unset.patch \
    file://ath12k/110-wifi-ath12k-fix-stride-mismatch-in-mac_phy_caps_parse.patch \
    file://393-wifi-mac80211-allow-peer-bssid-block-ack-for-apup.patch \
    file://900-wifi-ath12k-fall-back-to-mhi_power_down-on-old-kernels.patch \
    file://901-backports-add-compat-for-kernel-apis-newer-than-6.6.patch \
    file://904-wifi-ath12k-complete-the-checksum-of-4-address-frames.patch \
"
SRC_URI[sha256sum] = "6ec76a4cb0988b5382b2fc5053610a56ada90b8ef6a5a4f2807cd433badb9454"

S = "${WORKDIR}/backports-${PV}"

inherit module

DEPENDS += "bison-native flex-native"

# Same selection as OpenWrt's kmod-ath12k, plus the Atheros user regulatory hints.
BACKPORTS_CONFIG = " \
    CPTCFG_WLAN=y \
    CPTCFG_CFG80211=m \
    CPTCFG_CFG80211_CERTIFICATION_ONUS=y \
    CPTCFG_CFG80211_DEBUGFS=y \
    CPTCFG_MAC80211=m \
    CPTCFG_MAC80211_MESH=y \
    CPTCFG_MAC80211_DEBUGFS=y \
    CPTCFG_MAC80211_RC_MINSTREL=y \
    CPTCFG_MAC80211_RC_MINSTREL_HT=y \
    CPTCFG_MAC80211_RC_MINSTREL_VHT=y \
    CPTCFG_MAC80211_RC_DEFAULT_MINSTREL=y \
    CPTCFG_WLAN_VENDOR_ATH=y \
    CPTCFG_ATH_CARDS=m \
    CPTCFG_ATH_COMMON=m \
    CPTCFG_ATH_REG_DYNAMIC_USER_REG_HINTS=y \
    CPTCFG_QCOM_QMI_HELPERS=m \
    CPTCFG_ATH12K=m \
    CPTCFG_ATH12K_DEBUGFS=y \
"

BACKPORTS_MAKE_OPTS = " \
    KLIB_BUILD=${STAGING_KERNEL_BUILDDIR} \
    KLIB=${D} \
    MODPROBE=true \
    KBUILD_LDFLAGS_MODULE_PREREQ= \
"

do_configure() {
    # The kernel's own copies of these headers must be used, as in OpenWrt
    rm -rf ${S}/include/linux/ssb ${S}/include/linux/bcma ${S}/include/net/bluetooth
    rm -f ${S}/include/linux/cordic.h ${S}/include/linux/crc8.h ${S}/include/linux/eeprom_93cx6.h \
        ${S}/include/linux/wl12xx.h ${S}/include/linux/mhi.h ${S}/include/net/ieee80211.h \
        ${S}/backport-include/linux/bcm47xx_nvram.h
    for opt in ${BACKPORTS_CONFIG}; do
        echo "$opt"
    done > ${S}/.config
    # kconf runs on the build host
    oe_runmake ${BACKPORTS_MAKE_OPTS} \
        CC="${BUILD_CC}" CFLAGS="${BUILD_CFLAGS}" LDFLAGS="${BUILD_LDFLAGS}" \
        YACC="bison -y" LEX=flex allnoconfig
}

do_compile() {
    unset CFLAGS CPPFLAGS CXXFLAGS LDFLAGS
    kernel_sublevel=$(sed -n 's/^SUBLEVEL = //p' ${STAGING_KERNEL_DIR}/Makefile)
    oe_runmake ${BACKPORTS_MAKE_OPTS} \
        KERNEL_SUBLEVEL=$kernel_sublevel \
        EXTRA_CFLAGS="-I${S}/include" \
        KERNEL_PATH=${STAGING_KERNEL_DIR} \
        KERNEL_VERSION=${KERNEL_VERSION} \
        CC="${KERNEL_CC}" LD="${KERNEL_LD}" AR="${KERNEL_AR}" \
        OBJCOPY="${KERNEL_OBJCOPY}" STRIP="${KERNEL_STRIP}" \
        O=${STAGING_KERNEL_BUILDDIR} \
        modules
}

do_install() {
    moddir=${D}${nonarch_base_libdir}/modules/${KERNEL_VERSION}/updates/backports
    install -d $moddir
    find ${S} -name '*.ko' -exec install -m 0644 {} $moddir \;
}

# The modules replace the in-tree ones of the same name through updates/, so they must not be
# split into kernel-module-* packages that would clash with the kernel's.
PACKAGESPLITFUNCS:remove = "split_kernel_module_packages"
FILES:${PN} = "${nonarch_base_libdir}/modules/${KERNEL_VERSION}/updates/backports"
RRECOMMENDS:${PN} = "ath12k-firmware"
