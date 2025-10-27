hitter_board = open("Fantasy_Prep_2024.csv", "r")
pitcher_board = open("Fantasy_Prep_2024_Pitchers.csv", "r")
players_and_picks = open("Players_and_Projected_Picks.csv", "r")

players_pos = dict()
players_points = dict()
players_picks = dict()
my_team = dict()
my_picks = []
is_first_row = True

def get_player_value(player, pick_number, players_picks):
    if player == "":
        return -100
    return pick_number - players_picks[player]

def value_picks(players_pos, players_points, players_picks, pick_number):
    best_value = ""
    second_best = ""
    third_best = ""
    fourth_best = ""
    fifth_best = ""
    for player in players_picks:
        if get_player_value(player, pick_number, players_picks) > get_player_value(best_value, pick_number, players_picks):
            fifth_best = fourth_best
            fourth_best = third_best
            third_best = second_best
            second_best = best_value
            best_value = player
        elif get_player_value(player, pick_number, players_picks) > get_player_value(second_best, pick_number, players_picks):
            fifth_best = fourth_best
            fourth_best = third_best
            third_best = second_best
            second_best = player
        elif get_player_value(player, pick_number, players_picks) > get_player_value(third_best, pick_number, players_picks):
            fifth_best = fourth_best
            fourth_best = third_best
            third_best = player
        elif get_player_value(player, pick_number, players_picks) > get_player_value(fourth_best, pick_number, players_picks):
            fifth_best = fourth_best
            fourth_best = player
        elif get_player_value(player, pick_number, players_picks) > get_player_value(fifth_best, pick_number, players_picks):
            fifth_best = player
    print("The player with the best relative pick value is {}. He was projected to go at pick {}, about {} picks before now. He is projected for {} points."
          .format(best_value, players_picks[best_value], get_player_value(best_value, pick_number, players_picks), players_points[best_value]))
    print("2. {}, projected pick {}, {} before this. {} projected points."
          .format(second_best, players_picks[second_best], get_player_value(second_best, pick_number, players_picks), players_points[second_best]))
    print("3. {}, projected pick {}, {} before this. {} projected points."
          .format(third_best, players_picks[third_best], get_player_value(third_best, pick_number, players_picks), players_points[third_best]))
    print("4. {}, projected pick {}, {} before this. {} projected points."
          .format(fourth_best, players_picks[fourth_best], get_player_value(fourth_best, pick_number, players_picks), players_points[fourth_best]))
    print("5. {}, projected pick {}, {} before this. {} projected points."
          .format(fifth_best, players_picks[fifth_best], get_player_value(fifth_best, pick_number, players_picks), players_points[fifth_best]))

def position_check(position, my_team):
    position_count = 0
    for player in my_team:
        if my_team[player] == position:
            position_count += 1
    return position_count

def do_a_position_check(players_pos, players_points, players_picks):
    pos_to_check = input("Which position? ")     
    pos_best = ""
    second_best = ""
    third_best = ""
    fourth_best = ""
    fifth_best = ""        
    is_first_one = True
    for key in players_points:
        if players_pos[key] == pos_to_check:
            if is_first_one:
                is_first_one = False
                pos_best = key
                continue
            if players_points[key] > players_points[pos_best]:
                fifth_best = fourth_best
                fourth_best = third_best
                third_best = second_best
                second_best = pos_best
                pos_best = key
            elif second_best == "" or players_points[key] > players_points[second_best]:
                fifth_best = fourth_best
                fourth_best = third_best
                third_best = second_best
                second_best = key
            elif third_best == "" or players_points[key] > players_points[third_best]:
                fifth_best = fourth_best
                fourth_best = third_best
                third_best = key
            elif fourth_best == "" or players_points[key] > players_points[fourth_best]:
                fifth_best = fourth_best
                fourth_best = key
            elif fifth_best == "" or players_points[key] > players_points[fifth_best]:
                fifth_best = key
    print("The {} with the highest projected point total is {}, with {} points. He is projected to be pick {}."
              .format(pos_to_check, pos_best, players_points[pos_best], players_picks[pos_best]))
    print("2. {}, with {} projected points. He is projected to be pick {}.".format(second_best, players_points[second_best], players_picks[second_best]))
    print("3. {}, with {} projected points. He is projected to be pick {}.".format(third_best, players_points[third_best], players_picks[third_best]))
    print("4. {}, with {} projected points. He is projected to be pick {}.".format(fourth_best, players_points[fourth_best], players_picks[fourth_best]))
    print("5. {}, with {} projected points. He is projected to be pick {}.".format(fifth_best, players_points[fifth_best], players_picks[fifth_best]))
    again = input("Check another position? ")
    if again.lower() == "yes":
        do_a_position_check(players_pos, players_points, players_picks)    

def other_person_pick(players_pos, players_points):
    their_pick = input("Who is their selection? ")
    if their_pick not in players_pos:
        mis_or_no = input("Are you sure? This player isn't on my draft board. ")
        if mis_or_no.lower() != "yes":
            other_person_pick(players_pos, players_points)
        else:
            print("ok.")
    return their_pick
            
def take_a_pick(players_pos, players_points, players_picks, pick_number):
    highest_proj = ""
    second_highest = ""
    third_highest = ""
    fourth_highest = ""
    fifth_highest = ""
    print("It is your pick.")
    is_first_key = True
    for key in players_points:
        if is_first_key:
            is_first_key = False
            highest_proj = key
            continue
        if players_points[key] > players_points[highest_proj]:
            fifth_highest = fourth_highest
            fourth_highest = third_highest
            third_highest = second_highest
            second_highest = highest_proj
            highest_proj = key
        elif second_highest == "" or players_points[key] > players_points[second_highest]:
            fifth_highest = fourth_highest
            fourth_highest = third_highest
            third_highest = second_highest
            second_highest = key
        elif third_highest == "" or players_points[key] > players_points[third_highest]:
            fifth_highest = fourth_highest
            fourth_highest = third_highest
            third_highest = key
        elif fourth_highest == "" or players_points[key] > players_points[fourth_highest]:
            fifth_highest = fourth_highest
            fourth_highest = key
        elif fifth_highest == "" or players_points[key] > players_points[fifth_highest]:
            fifth_highest = key
    print("The highest projected player left is {}, {}, with {} projected points this year. He is projected to be pick {}"
          .format(highest_proj, players_pos[highest_proj], players_points[highest_proj], players_picks[highest_proj]))
    print("2. {}, {}, with {} points. Projected pick {}.".format(second_highest, players_pos[second_highest], players_points[second_highest], players_picks[second_highest]))
    print("3. {}, {}, with {} points. Projected pick {}.".format(third_highest, players_pos[third_highest], players_points[third_highest], players_picks[third_highest]))
    print("4. {}, {}, with {} points. Projected pick {}.".format(fourth_highest, players_pos[fourth_highest], players_points[fourth_highest], players_picks[fourth_highest]))
    print("5. {}, {}, with {} points. Projected pick {}.".format(fifth_highest, players_pos[fifth_highest], players_points[fifth_highest], players_picks[fifth_highest]))
    print("\n")
    value_picks(players_pos, players_points, players_picks, pick_number)
    position_check = input("Would you like to check a specific position? ")
    if position_check.lower() == "yes":
        do_a_position_check(players_pos, players_points, players_picks)   
    pick = input("Who is your selection? ")
    if pick not in players_pos:
        sure = input("Are you sure? This player isn't on my draft board. ")
        if sure.lower() != "yes":
            take_a_pick(players_pos, players_points, players_picks, pick_number)
        else:
            print("ok")
    return pick

for row in hitter_board:
    if is_first_row:
        is_first_row = False
        continue
    row = row.split(",")
    players_pos[row[0]] = row[1]
    players_points[row[0]] = row[-1]

is_first_pitchers = True
for row in pitcher_board:
    if is_first_pitchers:
        is_first_pitchers = False
        continue
    row = row.split(",")
    players_pos[row[0]] = row[1]
    players_points[row[0]] = row[-1]

is_first_picks = True
for row in players_and_picks:
    if is_first_picks:
        is_first_picks = False
        continue
    row = row.split(",")
    players_picks[row[0]] = row[1]

draft_over = False
overall_pick_number = 1
round_pick_number = 1
round_number = 1

pick_to_add = 1
while pick_to_add != 0:
    pick_to_add = int(input("What is your next pick? Put 0 if no more picks. "))
    my_picks.append(pick_to_add)

while not draft_over:
    if overall_pick_number in my_picks:
        my_pick = True
    else:
        my_pick = False
        
    print("ROUND {}, PICK {} (overall pick {})".format(round_number, round_pick_number, overall_pick_number))
        
    if my_pick:
        pick = take_a_pick(players_pos, players_points, players_picks, overall_pick_number)
        if pick not in players_pos:
            my_team[pick] = "???"
        my_team[pick] = players_pos[pick]
        del players_pos[pick]
        del players_points[pick]            
    else:
        their_pick = other_person_pick(players_pos, players_points)
        if their_pick in players_pos:
            del players_pos[their_pick]
            del players_points[their_pick]        
    
    if round_pick_number == 16:
        round_number += 1
        round_pick_number = 0
        #if round_number >= 20:
        over = input("Is the draft over? ")
        if over.lower() == "yes":
            draft_over = True
            print("NZ2045 2024 Roster:")
            for key in my_team:
                print(key, my_team[key])
    round_pick_number += 1
    overall_pick_number += 1


print(players_pos)