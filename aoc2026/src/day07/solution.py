import numpy as np

file_name = 'input/day07/real.txt' 

with open(file_name) as file:
    words = set(filter(lambda word: word.strip() == word.strip().upper(), file.read().split()))
    word_to_index = {word: i for i, word in enumerate(words)}

with open(file_name) as file:
    equations = len(list(file))

with open(file_name) as file:
    matrix = np.zeros((equations * 2, len(words) * 2))
    coefficients = np.zeros((equations * 2,))

    for i, line in enumerate(file):
        line = line.strip().split(' ')
        match line[2][0]:
            case 'a':
                x,y = map(int, line[3].split(','))
                matrix[i * 2,word_to_index[line[0]] * 2] = 1 
                coefficients[i * 2] = x
                matrix[i * 2 + 1,word_to_index[line[0]] * 2 + 1] = 1 
                coefficients[i * 2 + 1] = y
            case 'b':
                matrix[i * 2,word_to_index[line[0]] * 2] = 2
                matrix[i * 2,word_to_index[line[3]] * 2] = -1
                matrix[i * 2,word_to_index[line[5]] * 2] = -1
                matrix[i * 2 + 1,word_to_index[line[0]] * 2 + 1] = 2
                matrix[i * 2 + 1,word_to_index[line[3]] * 2 + 1] = -1
                matrix[i * 2 + 1,word_to_index[line[5]] * 2 + 1] = -1
            case _:
                x,y = map(int, line[2].split(','))
                matrix[i * 2,word_to_index[line[0]] * 2] = 1
                matrix[i * 2,word_to_index[line[4]] * 2] = -1
                coefficients[i * 2] = x
                matrix[i * 2 + 1,word_to_index[line[0]] * 2 + 1] = 1
                matrix[i * 2 + 1,word_to_index[line[4]] * 2 + 1] = -1
                coefficients[i * 2 + 1] = y

    print()
    print(matrix)
    print()
    print(coefficients)
    print()
    solve, _, _, _ = np.linalg.lstsq(matrix, coefficients)
    print()
    print(round(solve[word_to_index['SHOVEL'] * 2]), round(solve[word_to_index['SHOVEL'] * 2 + 1]))
    print(round(solve[word_to_index['X'] * 2]), round(solve[word_to_index['X'] * 2 + 1]))

    
