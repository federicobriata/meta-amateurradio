SUMMARY = "Qualcomm ath12k firmware for the WCN7850 and QCC2072 Wi-Fi 7 chips"
DESCRIPTION = "WCN7850 hw2.0 (Silex SX-PCEBE) and QCC2072 hw1.0 (VoxMicro C27) firmware from \
linux-firmware, which is too old in this release to have them."
HOMEPAGE = "https://git.kernel.org/pub/scm/linux/kernel/git/firmware/linux-firmware.git"
SECTION = "kernel"

# The license text comes from the same linux-firmware tag.
LICENSE = "Firmware-qualcommAtheros_ath10k"
LIC_FILES_CHKSUM = "file://${WORKDIR}/LICENSE.QualcommAtheros_ath10k;md5=cb42b686ee5f5cb890275e4321db60a8"
NO_GENERIC_LICENSE[Firmware-qualcommAtheros_ath10k] = "LICENSE.QualcommAtheros_ath10k"

FW_URI = "https://gitlab.com/kernel-firmware/linux-firmware/-/raw/${PV}"

SRC_URI = " \
    ${FW_URI}/LICENSES/LICENSE.QualcommAtheros_ath10k;name=license \
    ${FW_URI}/ath12k/WCN7850/hw2.0/amss.bin;name=wcn7850-amss;downloadfilename=ath12k-WCN7850-${PV}-amss.bin \
    ${FW_URI}/ath12k/WCN7850/hw2.0/m3.bin;name=wcn7850-m3;downloadfilename=ath12k-WCN7850-${PV}-m3.bin \
    ${FW_URI}/ath12k/WCN7850/hw2.0/board-2.bin;name=wcn7850-board;downloadfilename=ath12k-WCN7850-${PV}-board-2.bin \
    ${FW_URI}/ath12k/QCC2072/hw1.0/firmware-2.bin;name=qcc2072-fw;downloadfilename=ath12k-QCC2072-${PV}-firmware-2.bin \
    ${FW_URI}/ath12k/QCC2072/hw1.0/board-2.bin;name=qcc2072-board;downloadfilename=ath12k-QCC2072-${PV}-board-2.bin \
"
SRC_URI[license.sha256sum] = "337a55102138d7baa143ee4a4c6c91693e0113fece35d380b2a12109e8c23b3f"
SRC_URI[wcn7850-amss.sha256sum] = "43aadfd3df887f27de74020273aee484bac6a31dd53068f91baf2a9b094d6a68"
SRC_URI[wcn7850-m3.sha256sum] = "0e72f44df7defc269fe92dcea25d4d409046c04b77d41c510c52879b3dfc1055"
SRC_URI[wcn7850-board.sha256sum] = "6a98237c743d864773a547e81e23f0c6dc721dcd7331926bee7381e2152e00fd"
SRC_URI[qcc2072-fw.sha256sum] = "4c6a1be1f5bfad76319755ff76904abb21c4c7ece5293cc5f33a20b1f4c35254"
SRC_URI[qcc2072-board.sha256sum] = "6880d8e6d51292f6bb5f855965b4c2d1bca3fa0d8a70e68bd693d1e73ff43bf1"

S = "${WORKDIR}"

inherit allarch

do_compile[noexec] = "1"

do_install() {
    fwdir=${D}${nonarch_base_libdir}/firmware/ath12k
    install -d $fwdir/WCN7850/hw2.0 $fwdir/QCC2072/hw1.0
    install -m 0644 ${WORKDIR}/ath12k-WCN7850-${PV}-amss.bin $fwdir/WCN7850/hw2.0/amss.bin
    install -m 0644 ${WORKDIR}/ath12k-WCN7850-${PV}-m3.bin $fwdir/WCN7850/hw2.0/m3.bin
    install -m 0644 ${WORKDIR}/ath12k-WCN7850-${PV}-board-2.bin $fwdir/WCN7850/hw2.0/board-2.bin
    install -m 0644 ${WORKDIR}/ath12k-QCC2072-${PV}-firmware-2.bin $fwdir/QCC2072/hw1.0/firmware-2.bin
    install -m 0644 ${WORKDIR}/ath12k-QCC2072-${PV}-board-2.bin $fwdir/QCC2072/hw1.0/board-2.bin
}

FILES:${PN} = "${nonarch_base_libdir}/firmware/ath12k"

# The firmware images are ELF files for the chip's own CPUs.
INSANE_SKIP:${PN} += "arch"
