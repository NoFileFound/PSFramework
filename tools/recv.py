import re
import sys
import pyperclip

def main():
    if len(sys.argv) != 3:
        print("Usage: python recv.py packetNamespace packetName")
        return

    nnn = "transformice"
    zzz, xxxx = sys.argv[1:4]

    xxxx = re.sub(r'(?<!^)(?=[A-Z])', '_', xxxx).upper()
    class_name = "PacketRecv" + "".join(part.capitalize() for part in xxxx.split("_"))
    content = f'''package org.{nnn}.packets.recv.{zzz};

// Imports
import org.psframework.network.PSPacket;
import org.psframework.network.PSReceivePacket;
import org.psframework.network.PSReceivePacketException;
import org.{nnn}.GameServer;
import org.{nnn}.network.NetByteArray;
import org.{nnn}.network.NetSession;
import org.{nnn}.packets.PacketOpcodes;

@SuppressWarnings("unused")
@PSPacket(id = PacketOpcodes.RECV_{xxxx})
public final class {class_name} extends PSReceivePacket<GameServer, NetSession, NetByteArray> {{
    @Override
    public void handle(GameServer gameServer, NetSession client, NetByteArray psHeader, NetByteArray psData) throws PSReceivePacketException {{

    }}
}}'''
    pyperclip.copy(content)
    print("OK")

if __name__ == "__main__":
    main()