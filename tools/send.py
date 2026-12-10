import sys
import re
import pyperclip

def main():
    if len(sys.argv) != 3:
        print("Usage: python send.py packetNamespace packetName")
        return

    nnn = "transformice"
    zzz = sys.argv[1]
    xxx = sys.argv[2]
    opcode_name = re.sub(r'(?<!^)(?=[A-Z])', '_', xxx).upper()
    class_name = "PacketSend" + "".join(part.capitalize() for part in opcode_name.split("_"))
    content = f'''package org.{nnn}.packets.send.{zzz};

// Imports
import org.psframework.network.PSSendPacket;
import org.psframework.network.PSSendPacketException;
import org.psframework.utils.PSByteArray;
import org.{nnn}.packets.PacketOpcodes;

public final class {class_name} extends PSSendPacket {{
    /**
     * Creates a new packet of SEND_{opcode_name}.
     */
    public {class_name}() {{
        super(PacketOpcodes.SEND_{opcode_name});
    }}

    @Override
    public PSByteArray build() throws PSSendPacketException {{

    }}
}}
'''
    pyperclip.copy(content)
    print("OK")

if __name__ == "__main__":
    main()