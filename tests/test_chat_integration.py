import socket
import subprocess
import time
import unittest
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
JAVA_OUT = ROOT / "out"


class ChatServerIntegrationTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.server = subprocess.Popen(
            ["java", "-cp", str(JAVA_OUT), "com.chatapp.server.ChatServer"],
            cwd=ROOT,
            stdout=subprocess.DEVNULL,
            stderr=subprocess.DEVNULL,
        )

    @classmethod
    def tearDownClass(cls):
        cls.server.terminate()
        try:
            cls.server.wait(timeout=5)
        except subprocess.TimeoutExpired:
            cls.server.kill()
            cls.server.wait(timeout=5)

    def connect_client(self):
        deadline = time.time() + 10
        while time.time() < deadline:
            try:
                sock = socket.create_connection(("127.0.0.1", 5000), timeout=2)
                sock.settimeout(3)
                reader = sock.makefile("r", encoding="utf-8", newline="\n")
                return sock, reader
            except OSError:
                time.sleep(0.1)
        self.fail("Chat server did not start listening on port 5000")

    def read_line(self, reader):
        line = reader.readline()
        self.assertNotEqual(line, "", "Expected a server message but the connection closed")
        return line.strip()

    def test_two_clients_receive_join_and_chat_broadcasts(self):
        alice_sock, alice_reader = self.connect_client()
        bob_sock = None
        try:
            self.assertIn("Welcome", self.read_line(alice_reader))
            alice_sock.sendall(b"Alice\n")
            self.assertEqual("Alice joined the chat.", self.read_line(alice_reader))

            bob_sock, bob_reader = self.connect_client()
            self.assertIn("Welcome", self.read_line(bob_reader))
            bob_sock.sendall(b"Bob\n")

            self.assertEqual("Bob joined the chat.", self.read_line(alice_reader))
            self.assertEqual("Bob joined the chat.", self.read_line(bob_reader))

            alice_sock.sendall(b"hello from Alice\n")
            expected = "Alice: hello from Alice"
            self.assertEqual(expected, self.read_line(alice_reader))
            self.assertEqual(expected, self.read_line(bob_reader))

            alice_sock.sendall(b"exit\n")
            self.assertEqual("Alice left the chat.", self.read_line(bob_reader))
        finally:
            alice_sock.close()
            if bob_sock is not None:
                bob_sock.close()


if __name__ == "__main__":
    unittest.main(verbosity=2)
