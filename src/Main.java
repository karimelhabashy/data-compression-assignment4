import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import java.util.List;

class CompressionDecompressionGUI extends JFrame {

    private JTextField fileNameField;
    private JTextField codeBookSizeField;
    private JTextField decompressFileNameField;

    public CompressionDecompressionGUI() {
        initializeUI();
    }




    private void initializeUI() {
        setTitle("Vector Quantization");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        JLabel titleLabel = new JLabel("Vector Quantization");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        add(titleLabel, gbc);


        gbc.gridy = 1;
        gbc.gridwidth = 1;
        JLabel compressLabel = new JLabel("Enter file name to be compressed:");
        compressLabel.setHorizontalAlignment(JLabel.LEFT);
        add(compressLabel, gbc);

        gbc.gridx = 1;
        fileNameField = new JTextField();
        fileNameField.setPreferredSize(new Dimension(200, 30));
        add(fileNameField, gbc);

        gbc.gridx = 2;
        JButton browseCompressButton = new JButton("Browse");
        browseCompressButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser fileChooser = new JFileChooser();
                int result = fileChooser.showOpenDialog(CompressionDecompressionGUI.this);
                if (result == JFileChooser.APPROVE_OPTION) {
                    File selectedFile = fileChooser.getSelectedFile();
                    fileNameField.setText(selectedFile.getAbsolutePath());
                }
            }
        });
        add(browseCompressButton, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        JLabel codeBookSizeLabel = new JLabel("Enter code book size:");
        codeBookSizeLabel.setHorizontalAlignment(JLabel.LEFT);
        add(codeBookSizeLabel, gbc);

        gbc.gridx = 1;
        codeBookSizeField = new JTextField();
        codeBookSizeField.setPreferredSize(new Dimension(200, 30));
        add(codeBookSizeField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        JLabel vectorSizeLabel = new JLabel("Enter vector size:");
        vectorSizeLabel.setHorizontalAlignment(JLabel.LEFT);
        add(vectorSizeLabel, gbc);

        gbc.gridx = 1;
        JTextField vectorSizeField = new JTextField();
        vectorSizeField.setPreferredSize(new Dimension(200, 30));
        add(vectorSizeField, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        JButton compressButton = new JButton("Compress");
        compressButton.setPreferredSize(new Dimension(400, 40));
        compressButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String fileName = fileNameField.getText();
                String codeBookSize = codeBookSizeField.getText();
                String vectorSize = vectorSizeField.getText();
                if (!fileName.isEmpty() && !codeBookSize.isEmpty() && !vectorSize.isEmpty()) {
                    try {
                        performCompression(fileName, codeBookSize, vectorSize);
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    }
                } else {
                    JOptionPane.showMessageDialog(CompressionDecompressionGUI.this, "Please enter both file path, the size of the code book, and the vector size.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        add(compressButton, gbc);

        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        JLabel decompressLabel = new JLabel("Enter file name to decompress:");
        decompressLabel.setHorizontalAlignment(JLabel.LEFT);
        add(decompressLabel, gbc);

        gbc.gridx = 1;
        decompressFileNameField = new JTextField();
        decompressFileNameField.setPreferredSize(new Dimension(200, 30));
        add(decompressFileNameField, gbc);

        gbc.gridx = 2;
        JButton browseDecompressButton = new JButton("Browse");
        browseDecompressButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser fileChooser = new JFileChooser();
                int result = fileChooser.showOpenDialog(CompressionDecompressionGUI.this);
                if (result == JFileChooser.APPROVE_OPTION) {
                    File selectedFile = fileChooser.getSelectedFile();
                    decompressFileNameField.setText(selectedFile.getAbsolutePath());
                }
            }
        });
        add(browseDecompressButton, gbc);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 3;
        JButton decompressButton = new JButton("Decompress");
        decompressButton.setPreferredSize(new Dimension(300, 40));
        decompressButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String decompressFileName = decompressFileNameField.getText();
                if (!decompressFileName.isEmpty()) {
                    try {
                        performDecompression(decompressFileName);
                    } catch (FileNotFoundException ex) {
                        throw new RuntimeException(ex);
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    }
                    JOptionPane.showMessageDialog(CompressionDecompressionGUI.this, "Decompression successful!");
                } else {
                    JOptionPane.showMessageDialog(CompressionDecompressionGUI.this, "Please enter valid input!",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        add(decompressButton, gbc);

        pack();
        setLocationRelativeTo(null);
    }

    private int[][] readImage(String filePath) {
        File file = new File(filePath);
        BufferedImage image;
        try {
            image = ImageIO.read(file);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }

        int width = image.getWidth();
        int height = image.getHeight();
        int[][] imagePixels = new int[height][width];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = image.getRGB(x, y);
                int red = (pixel >> 16) & 0xff;
                imagePixels[y][x] = red;
            }
        }

        return imagePixels;
    }
    private List<int[][]> extractVectors(int[][] image, int vectorSize) {
        List<int[][]> allVectors = new ArrayList<>();
        int height = image.length;
        int width = image[0].length;

        for (int row = 0; row < height; row += vectorSize) {
            for (int col = 0; col < width; col += vectorSize) {
                int[][] vector = new int[vectorSize][vectorSize];

                for (int vectorRow = 0; vectorRow < vectorSize; vectorRow++) {
                    for (int vectorCol = 0; vectorCol < vectorSize; vectorCol++) {
                        vector[vectorRow][vectorCol] = image[row + vectorRow][col + vectorCol];
                    }
                }

                allVectors.add(vector);
            }
        }

        return allVectors;
    }
    private Map<int[][], Vector<int[][]>> createCodeBook(List<int[][]> vectors, int codeBookSize, int vectorSize) {
        Map<int[][], Vector<int[][]>> codeBook = new HashMap<>();
        int[][] averageVec = avgCalculator(vectors, vectorSize);
        codeBook.put(averageVec, new Vector<>());

        while (codeBook.size() < codeBookSize) {
            codeBook = split(codeBook, vectorSize);
            codeBook = updateCodeBook(codeBook, vectors, vectorSize);
            codeBook = avgOfBook(codeBook, vectorSize);
        }

        return codeBook;
    }
    private int[][] avgCalculator(List<int[][]> pixelVector, int vectorSize) {
        int[][] sum = new int[vectorSize][vectorSize];
        int numOfVectors = pixelVector.size();

        for (int[][] vector : pixelVector) {
            for (int row = 0; row < vectorSize; row++) {
                for (int col = 0; col < vectorSize; col++) {
                    sum[row][col] += vector[row][col];
                }
            }
        }

        int[][] average = new int[vectorSize][vectorSize];

        for (int row = 0; row < vectorSize; row++) {
            for (int col = 0; col < vectorSize; col++) {
                average[row][col] = sum[row][col] / numOfVectors;
            }
        }

        return average;
    }
    private Map<int[][], Vector<int[][]>> split(Map<int[][], Vector<int[][]>> codeBook, int vectorSize) {
        Map<int[][], Vector<int[][]>> result = new HashMap<>();

        for (int[][] vector : codeBook.keySet()) {
            int[][] v1 = new int[vectorSize][vectorSize];
            int[][] v2 = new int[vectorSize][vectorSize];

            for (int row = 0; row < vectorSize; row++) {
                for (int col = 0; col < vectorSize; col++) {
                    v1[row][col] = vector[row][col] + 1;
                    v2[row][col] = vector[row][col] - 1;
                }
            }

            result.put(v1, new Vector<>());
            result.put(v2, new Vector<>());
        }

        return result;
    }
    private Map<int[][], Vector<int[][]>> updateCodeBook(Map<int[][], Vector<int[][]>> oldCodeBook, List<int[][]> vPixels, int vectorSize) {
        Map<int[][], Vector<int[][]>> updatedBook = new HashMap<>();

        for (int[][] vector : vPixels) {
            int[][] key = assignBestMatchVector(vector, oldCodeBook, vectorSize);

            if (updatedBook.containsKey(key)) {
                updatedBook.get(key).add(vector);
            } else {
                updatedBook.put(key, new Vector<>());
                updatedBook.get(key).add(vector);
            }
        }

        return updatedBook;
    }
    private int eSquareCalc(int[][] vec1, int[][] vec2, int vectorSize) {
        int sum = 0;

        for (int row = 0; row < vectorSize; row++) {
            for (int col = 0; col < vectorSize; col++) {
                int error = vec1[row][col] - vec2[row][col];
                sum += error * error;
            }
        }

        return sum;
    }
    private int[][] assignBestMatchVector(int[][] vector, Map<int[][], Vector<int[][]>> codeBook, int vectorSize) {
        int min = Integer.MAX_VALUE;
        int[][] nearest = null;

        for (int[][] vec : codeBook.keySet()) {
            int error = eSquareCalc(vector, vec, vectorSize);

            if (error < min) {
                min = error;
                nearest = vec;
            }
        }

        return nearest;
    }
    private Map<int[][], Vector<int[][]>> avgOfBook(Map<int[][], Vector<int[][]>> codeBook, int vectorSize) {
        Map<int[][], Vector<int[][]>> newCodeBook = new HashMap<>();

        for (int[][] vector : codeBook.keySet()) {
            int[][] average = avgCalculator(codeBook.get(vector), vectorSize);
            newCodeBook.put(average, new Vector<>());
        }

        return newCodeBook;
    }
    private Vector<int[][]> quantizeImage(Map<int[][], Vector<int[][]>> codeBook, List<int[][]> vectorPixels) {
        Vector<int[][]> quantizedImage = new Vector<>();

        for (int[][] vector : vectorPixels) {
            int[][] nearest = assignBestMatchVector(vector, codeBook, vector[0].length);
            quantizedImage.add(nearest);
        }

        return quantizedImage;
    }
    private int[] createBookIndex(Map<int[][], Vector<int[][]>> codeBook, Vector<int[][]> compressedImage) {
        List<int[][]> listOfKeys = codeBook.keySet().stream().toList();
        return compressedImage.stream()
                .map(vector -> listOfKeys.indexOf(vector))
                .mapToInt(Integer::intValue)
                .toArray();
    }
    public void performCompression(String filePath, String codeBookS, String vectorS) throws IOException {

        int vectorSize = Integer.parseInt(vectorS);
        int codeBookSize = Integer.parseInt(codeBookS);

        if (!((codeBookSize > 0) && ((codeBookSize & (codeBookSize - 1)) == 0))) {
            JOptionPane.showMessageDialog(null, "Please enter a valid code book size which should be a power of 2 (1, 2, 4, 8, 16, etc.).", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int[][] image = readImage(filePath);

        if (image == null) {
            JOptionPane.showMessageDialog(null, "Error loading the image.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<int[][]> allVectors = extractVectors(image, vectorSize);
        Map<int[][], Vector<int[][]>> codeBook = createCodeBook(allVectors, codeBookSize, vectorSize);
        Vector<int[][]> compressedImage = quantizeImage(codeBook, allVectors);
        int[] bookIndex = createBookIndex(codeBook, compressedImage);


        DataOutputStream outputStream = new DataOutputStream(new FileOutputStream("C:\\Users\\karum\\OneDrive\\Desktop\\Year 3\\Data Compression\\Assignment 4\\VectorQuantanization\\compressed.bin"));
        outputStream.writeByte(vectorSize);
        outputStream.writeShort(codeBook.size());
        for (int[][] vector : codeBook.keySet()) {
            for (int i = 0; i < vectorSize; i++) {
                for (int j = 0; j < vectorSize; j++) {
                    outputStream.writeByte(vector[i][j]);
                }
            }
        }
        outputStream.writeShort(image.length);
        outputStream.writeShort(image[0].length);
        for (int i : bookIndex) {
            outputStream.writeByte(i);
        }
        outputStream.close();
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    public void imageBuilder(Vector<int[][]> codeBook, int[] indexBook, int h, int w, int vectorSize){
        
        int[][] image = new int[h][w];
        
        
        int row = 0, col = 0, i = 0;

        while (i < indexBook.length) {
            int[][] vector = codeBook.get(indexBook[i]);

            int vectorRow = 0;
            while (vectorRow < vectorSize) {
                int vectorCol = 0;
                while (vectorCol < vectorSize) {
                    image[row + vectorRow][col + vectorCol] = vector[vectorRow][vectorCol];
                    vectorCol++;
                }
                vectorRow++;
            }

            col += vectorSize;
            if (col >= w) {
                col = 0;
                row += vectorSize;
                if (row >= h) {
                    break;
                }
            }
            i++;
        }

        try {
            BufferedImage image2 = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            for (row = 0; row < h; row++){
                for (col = 0; col < w; col++){
                    int pixel = image[row][col];
                    image2.setRGB(col, row, (pixel << 16) | (pixel << 8) | pixel);
                }
            }
            ImageIO.write(image2, "bmp", new File("decompressed_image.bmp"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public Vector<int[][]> readCodeBook(int codeBookSize, int vectorSize, DataInputStream inputStream){

        Vector<int[][]> codeBook = new Vector<>();
        try {
            for (int i = 0; i < codeBookSize; i++) {
                int[][] vector = new int[vectorSize][vectorSize];

                for (int row = 0; row < vectorSize; row++) {

                    for (int col = 0; col < vectorSize; col++) {
                        vector[row][col] = inputStream.readUnsignedByte();
                    }
                }

                codeBook.add(vector);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
        return codeBook;
    }
    private void performDecompression(String fileName) throws IOException {

        DataInputStream inputStream = new DataInputStream(new FileInputStream(fileName));
        int vectorSize = inputStream.readUnsignedByte();
        int codeBookSize = inputStream.readUnsignedShort();

        Vector<int[][]> codeBook = readCodeBook(codeBookSize, vectorSize, inputStream);

        int height = inputStream.readUnsignedShort();
        int width = inputStream.readUnsignedShort();
        int[] bookIndex = new int[height * width];
        int index = 0;
        while (inputStream.available() > 0) {
            bookIndex[index] = inputStream.readUnsignedByte();
            index++;
        }

        imageBuilder(codeBook, bookIndex, height, width, vectorSize);

    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new CompressionDecompressionGUI().setVisible(true);
            }
        });
    }
}
