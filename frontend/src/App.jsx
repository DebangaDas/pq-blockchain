import { useState, useEffect } from "react";
import axios from "axios";
import "./App.css";

function App() {

const [username, setUsername] = useState("");
const [response, setResponse] = useState("");
const [sender, setSender] = useState("");
const [receiver, setReceiver] = useState("");
const [amount, setAmount] = useState("");
const [transactionResponse, setTransactionResponse] = useState("");
const [blockchain, setBlockchain] = useState([]);
const [verifiedBlockchain, setVerifiedBlockchain] = useState(null);

  const [users, setUsers] = useState([]);

  const createUser = async () => {

    try {

      const res = await axios.post(
        "http://localhost:8081/crypto/createUser",
        {
          username: username
        }
      );

      setResponse(
        `User Created: ${res.data.username} (ID: ${res.data.id})`
      );

      setUsername("");

      loadUsers();

    } catch (error) {

      console.error(error);

      setResponse("Failed to create user");
    }
  };

  const loadUsers = async () => {

  try {

    const res = await axios.get(
      "http://localhost:8081/crypto/getAllUsers"
    );

    setUsers(res.data.usernames);

  } catch (error) {

    console.error(error);
  }
};

 const createTransaction = async () => {

  try {

    const res = await axios.post(
      "http://localhost:8081/crypto/createTransaction",
      {
        sender: sender,
        receiver: receiver,
        amount: Number(amount)
      }
    );

    setTransactionResponse(res.data.status);

    setSender("");
setReceiver("");
setAmount("");

  } catch (error) {

    console.error(error);

    setTransactionResponse("Failed to create transaction");
  }

};

const getBlockchain = async () => {

  try {

    const res = await axios.get(
      "http://localhost:8081/crypto/getBlockchain"
    );

    setBlockchain(res.data.blockchain);

  } catch (error) {

    console.error(error);

  }

};

const verifyBlockchain = async () => {

  try {

    const res = await axios.get(
      "http://localhost:8081/crypto/verifyBlockchain"
    );

    setVerifiedBlockchain(res.data);

  } catch (error) {

    console.error(error);

  }

};


  useEffect(() => {
  loadUsers();
}, []);

 return (
  <div className="container">

    <h1 className="title">
      PQ Blockchain
    </h1>

    <p className="subtitle">
      Post-Quantum Blockchain using ML-DSA & SHA-256
    </p>

    {/* Create User */}

    <div className="card-full">

      <h2>Create User</h2>

      <input
        type="text"
        placeholder="Enter Username"
        value={username}
        onChange={(e) => setUsername(e.target.value)}
      />

      <button onClick={createUser}>
        Create User
      </button>

      <p>{response}</p>

    </div>

    {/* Create Transaction */}

    <div className="card-full">

      <h2>Create Transaction</h2>

      <label>Sender</label>

      <select
        value={sender}
        onChange={(e) => setSender(e.target.value)}
      >
        <option value="">Select Sender</option>

        {users.map((user) => (
          <option key={user} value={user}>
            {user}
          </option>
        ))}

      </select>

      <label>Receiver</label>

      <select
        value={receiver}
        onChange={(e) => setReceiver(e.target.value)}
      >
        <option value="">Select Receiver</option>

        {users.map((user) => (
          <option key={user} value={user}>
            {user}
          </option>
        ))}

      </select>

      <label>Amount</label>

      <input
        type="number"
        placeholder="Enter Amount"
        value={amount}
        onChange={(e) => setAmount(e.target.value)}
      />

      <button onClick={createTransaction}>
        Create Transaction
      </button>

      <p>{transactionResponse}</p>

    </div>

    {/* Blockchain */}

    <div className="card-full">

      <h2>Blockchain</h2>

      <button onClick={getBlockchain}>
        Get Blockchain
      </button>

      {blockchain.map((block) => (

        <div key={block.blockId} className="message-card">

          <p><strong>Block:</strong> {block.blockId}</p>

          <p><strong>Previous Hash:</strong> {block.previousHash}</p>

          <p><strong>Current Hash:</strong> {block.currentHash}</p>

          <p><strong>Sender:</strong> {block.sender}</p>

          <p><strong>Receiver:</strong> {block.receiver}</p>

          <p><strong>Amount:</strong> {block.amount}</p>

          <p><strong>Signature:</strong> {block.signature.substring(0, 20)}...
{block.signature.substring(block.signature.length - 20)}</p>

          <p><strong>Timestamp:</strong> {block.timestamp}</p>

        </div>

      ))}

    </div>

    {/* Verify Blockchain */}

    <div className="card-full">

      <h2>Verify Blockchain</h2>

      <button onClick={verifyBlockchain}>
        Verify Blockchain
      </button>

      {verifiedBlockchain && (

        <>

          <h3>

            Overall Blockchain :

            {" "}

            {verifiedBlockchain.blockchainValid ? "✅ VALID" : "❌ INVALID"}

          </h3>

          {verifiedBlockchain.blockchain.map((block) => (

            <div
              key={block.blockId}
              className="message-card"
            >

              <p><strong>Block:</strong> {block.blockId}</p>

              <p><strong>Sender:</strong> {block.sender}</p>

              <p><strong>Receiver:</strong> {block.receiver}</p>

              <p><strong>Amount:</strong> {block.amount}</p>

              <p>

                <strong>Signature:</strong>{" "}

                {block.signatureValid ? "✅ Valid" : "❌ Invalid"}

              </p>

              <p>

                <strong>Hash:</strong>{" "}

                {block.hashValid ? "✅ Valid" : "❌ Invalid"}

              </p>

            </div>

          ))}

        </>

      )}

    </div>

  </div>
);
}

export default App;